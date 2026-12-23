# Лабораторная работа №4 · вариант 766540

JDK 17, Maven 3, WildFly 32. Две страницы Thymeleaf: статистика в /lab4/ и график в /lab4/points. История хранится в одном Spring-бине на приложение. После перезапуска или повторного развёртывания она пуста.

## Сборка и передача

На компьютере открыть PowerShell в каталоге с pom.xml:

```powershell
java -version
mvn -version
mvn clean package
ssh -p 2222 s501237@helios.cs.ifmo.ru 'mkdir -p ~/Web/lab4'
scp -P 2222 .\target\lab4.war s501237@helios.cs.ifmo.ru:Web/lab4/
ssh -p 2222 s501237@helios.cs.ifmo.ru
```

## WildFly на Helios

Используется тот же standalone и выданные порты, что у ЛР3. Для первой установки скачать стандартный ZIP WildFly 32.0.0.Final с wildfly.org/downloads, перенести ZIP на Helios через scp и распаковать в ~/wildfly-lab3. Для уже работающего экземпляра достаточно обновить WAR.

В sh на Helios:

```sh
export JBOSS_HOME="$HOME/wildfly-lab3/wildfly-32.0.0.Final"
DEPLOY="$JBOSS_HOME/standalone/deployments"
cp "$HOME/Web/lab4/lab4.war" "$DEPLOY/lab4.war.new" &&
mv "$DEPLOY/lab4.war.new" "$DEPLOY/lab4.war" &&
touch "$DEPLOY/lab4.war.dodeploy"
```

Если экземпляр остановлен, запустить его в этом окне:

```sh
"$JBOSS_HOME/bin/standalone.sh" -c standalone.xml -b 0.0.0.0
```

В другом SSH-терминале проверить lab4.war.deployed в deployments и HTTP listener в standalone/log/server.log. Для профиля ЛР3 с HTTP на 20000 открыть туннель из нового PowerShell:

```powershell
ssh -N -o ExitOnForwardFailure=yes -p 2222 -L 127.0.0.1:8080:127.0.0.1:20000 s501237@helios.cs.ifmo.ru
```

Открыть http://127.0.0.1:8080/lab4/. Если туннель ЛР3 уже работает с этими портами, достаточно открыть новый путь. Для нового профиля standalone задать HTTP и остальные активные socket-binding по своему portbase до запуска. На чистом локальном WildFly можно скопировать WAR в standalone/deployments, запустить bin/standalone.bat и открыть тот же URL без туннеля.


