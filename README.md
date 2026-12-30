# AeonPojoBindingLib

**AeonPojoBindingLib** is a small Java library that connects your data to a Swing window. When the data changes, the window shows it. When the user changes the window, the data is updated. It takes care of the Swing thread for you.

| | |
|---|---|
| **Language** | Java 21 or later |
| **Build tool** | Maven |
| **Version** | 1.3 |
| **Dependencies** | None, only the JDK (JUnit for the tests) |
| **Java module** | `com.aeongames.edi.utils.pojo` |
| **License** | MPL-2.0 |

## How it works

```
 your thread              the library                    Swing thread
┌──────────┐ setValue  ┌──────────┐  change  ┌────────┐  update  ┌────────┐
│ your code│ ────────► │ property │ ───────► │ binder │ ───────► │ JLabel │
└──────────┘           └──────────┘          └────────┘          └────────┘
                             ▲                    │  the user changes it │
                             └────────────────────┴──────────────────────┘
```

## Build

You need JDK 21 or later, and Maven.

```
git clone https://github.com/ECartman/AeonPojoBindingLib.git
cd AeonPojoBindingLib
mvn install
```

This runs the tests, creates the jar in the `target` folder, and adds the library to your local Maven repository. The library is not on Maven Central, so you need this step before you use it.

## Use it in a project

Add this to the `pom.xml` of your project:

```xml
<dependency>
    <groupId>com.aeongames.edi.utils.pojo</groupId>
    <artifactId>AeonPojoBindLib</artifactId>
    <version>1.3</version>
</dependency>
```

If your project has a `module-info.java`, also add this line to it:

```
requires com.aeongames.edi.utils.pojo;
```

## Example

```java
PropertyPojo<String> status = new PropertyPojo<>("Ready");
JLabel label = new JLabel();

// create the binding in the Swing thread. the label shows "Ready"
JLabelComponentBind binding = new JLabelComponentBind(label, status);

// from any thread
status.setValue("Working...");

// when you do not need it any more
binding.Unbound();
```

## Properties

| Class | Holds |
|---|---|
| `PropertyPojo<T>` | Any value |
| `BooleanPropertyPojo`, `IntegerPropertyPojo` | `Boolean` or `Integer`, with some shortcuts |
| `PathPropertyPojo` | A file or folder path. It can have rules, for example "must be a folder that exists" |
| `FastPropertyPojo<T>` | Any value, with finer locks for many threads |

## Bindings

| Class | Component | Direction |
|---|---|---|
| `JLabelComponentBind` | `JLabel` text | Both |
| `JtextComponentBind` | Text box | Both |
| `JtextPathBind` | Text box with a path | Both |
| `JSpinnerComponentBind` | `JSpinner` with whole numbers | Both |
| `JprogressComponentBind` | `JProgressBar` value | Property to window |
| `JtextComponentAppendUpdateBind` | Text area that adds each new value at the end, like a log | Property to window |
| `MCBoolCompEnableBind` | Enables or disables one or more components | Property to window |
| `MCBoolEditableBind` | Makes one or more text boxes editable or not | Property to window |
| `MCBoolProbarIndeterminate` | `JProgressBar` without a known end | Property to window |

For another component, extend `BaseBiDirectionalBind`.

## Good to know

- **Start value:** the window shows the value of the property from the start. If the property is `null`, it takes the value from the window. Several bindings let you choose the side with `BindSync`.
- **Repeated values:** `PropertyPojo` ignores a value that is equal to the current one. Its listeners are not called.
- **Fast changes:** if a property changes many times before the window is updated, the window shows only the last value. `JtextComponentAppendUpdateBind` is different: it shows them all.
- **`FastPropertyPojo`:** it does not ignore repeated values, and with several threads a listener can miss a value in the middle, but not the last one.
- **Path box:** while the text is blank or is not a valid path, the property keeps its last path. Use `hasValidPath()` to tell the user.
- **Path rules:** a blank text means "no path", not the current folder. The rules read the disk, so a slow network folder can make typing slow.
- **Whole numbers only:** a spinner with decimals sets the property to `null`.

## Changes in 1.3

- The window shows the value of the property from the start. Before, both sides kept their own value. Use `BindSync.DONT_SYNC` for the old behavior.
- `FastPropertyPojo` no longer blocks when several threads write.
- `Unbound()` disconnects everything, also after the document or the model of the component was replaced.
- All the setters of `PathPropertyPojo` use the same rules.
- `negated` is also used for the start value.
- A listener can remove itself while it is called.

## Contributing

Pull requests are welcome. For major changes, please open an issue first to discuss what you would like to change.

Please update the tests too, and run them with `mvn test`. They do not need a screen. Your contribution will be under the same license, MPL-2.0.

## License

Copyright © 2025-2026 Eduardo Vindas Cordoba.

This library is under the [Mozilla Public License 2.0](LICENSE). In short: you can use it in any program, also in closed and commercial ones. If you distribute changed versions of these files, you must share the source code of those files under the same license.
