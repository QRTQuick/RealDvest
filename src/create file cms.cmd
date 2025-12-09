echo.> filename.txt
type nul > Main.java  
E:\code base\RealDvest>javac -cp ".;C:\java libaries\gson-2.10.1.jar;C:\java libaries\okhttp-4.12.0.jar;C:\java libaries\okio-3.6.0.jar;C:\javafx-sdk-20.0.2\lib\*" -d out src\app\Main.java src\controllers\*.java src\firebase\*.java src\models\*.java

warning: unknown enum constant DeprecationLevel.ERROR
  reason: class file for kotlin.DeprecationLevel not found
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
src\firebase\FirebaseChatService.java:45: error: cannot access ByteString
        RequestBody rb = RequestBody.create(json, MediaType.parse("application/json"));
                                    ^
  class file for okio.ByteString not found
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.ERROR
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
warning: unknown enum constant DeprecationLevel.WARNING
1 error
75 warnings

E:\code base\RealDvest>java -cp ".;C:\java libaries\gson-2.10.1.jar;C:\java libaries\okhttp-4.12.0.jar;C:\java libaries\okio-3.6.0.jar;out" --module-path "C:\javafx-sdk-20.0.2\lib" --add-modules javafx.controls,javafx.fxml app.Main
java.lang.reflect.InvocationTargetException
        at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:119)
        at java.base/java.lang.reflect.Method.invoke(Method.java:578)
        at javafx.graphics@20.0.2/com.sun.javafx.application.LauncherImpl.launchApplicationWithArgs(LauncherImpl.java:464)
        at javafx.graphics@20.0.2/com.sun.javafx.application.LauncherImpl.launchApplication(LauncherImpl.java:363)
        at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104)
        at java.base/java.lang.reflect.Method.invoke(Method.java:578)
        at java.base/sun.launcher.LauncherHelper$FXHelper.main(LauncherHelper.java:1081)
Caused by: java.lang.NoClassDefFoundError: models/UserSession
        at app.Main.main(Main.java:39)
        at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104)
        ... 6 more
Caused by: java.lang.ClassNotFoundException: models.UserSession
        at java.base/jdk.internal.loader.BuiltinClassLoader.loadClass(BuiltinClassLoader.java:641)
        at java.base/jdk.internal.loader.ClassLoaders$AppClassLoader.loadClass(ClassLoaders.java:188)
        at java.base/java.lang.ClassLoader.loadClass(ClassLoader.java:521)
        ... 8 more
Exception running application app.Main

E:\code base\RealDvest>