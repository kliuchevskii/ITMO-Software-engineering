# Лабораторная работа № 3 · вариант 655247

Приложение рассчитано на JDK 17 и WildFly с поддержкой Jakarta EE 10. Исходники сервлетов находятся в src/main/java/lab, JSP и ресурсы интерфейса — в src/main/webapp.

## Сборка

Из корня проекта выполнить `mvn clean package`. На Helios можно собрать без Maven, используя API установленного WildFly: задайте JBOSS_HOME и выполните `sh build.sh`. Оба способа создают target/lab3.war.

## Развёртывание в standalone

Использовать личную копию каталога standalone, чтобы отделить конфигурацию и развёртывания от других пользователей. В команды подставить путь к установленному WildFly и свой выданный HTTP-порт. Базовый порт HTTP стандартной конфигурации — 8080. Смещение применяется также к остальным портам. Убедится, что они разрешены и свободны!!!

```sh
export JBOSS_HOME=/путь/к/wildfly
export HTTP_PORT=числовой_порт
BASE="$HOME/lab3-standalone"
test -d "$BASE" || cp -R "$JBOSS_HOME/standalone" "$BASE"
cp target/lab3.war "$BASE/deployments/lab3.war"
touch "$BASE/deployments/lab3.war.dodeploy"
"$JBOSS_HOME/bin/standalone.sh" -c standalone.xml -b 0.0.0.0 \
  -Djboss.server.base.dir="$BASE" -Djboss.socket.binding.port-offset=$((HTTP_PORT-8080))
```

В другом терминале проверить наличие deployments/lab3.war.deployed в личном каталоге standalone и открыть `http://адрес-сервера:порт/lab3/`. Если появился файл .failed, причина записана в нём и в log/server.log.

## Проверка в браузере

Проверить работу приложения в браузере
