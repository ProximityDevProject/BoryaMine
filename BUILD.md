# Исходники дополнения

В journey находится слой изменений GG_godd. Для сборки нужны исходный файл mcfriend 1.0.0 (borya.jar), JDK 21, Fabric Loader, Fabric API 0.116.15, клиент Minecraft 1.21.1 и Yarn для 1.21.1.

1. В рабочем пространстве Fabric Loom с Yarn подключите borya.jar как локальную зависимость modImplementation. В качестве каталога Java используйте journey. Пакеты указаны внутри файлов. Нужны оба набора классов, client и main.
2. Соберите классы дополнения и преобразуйте имена из named в intermediary через remapJar или Tiny Remapper. Сохраните результат как journey-i.jar. Имена в клиентских миксинах уже записаны в intermediary.
3. Поместите borya.jar и journey-i.jar рядом с pack.py и LocalOnly.java. Поместите asm-9.8.jar и asm-tree-9.8.jar в каталог loader. Перед сборкой очистите старые выходные классы. Запустите python3 pack.py. Упаковщик берёт из journey-i.jar только классы и добавляет ресурсы из assets.
4. Готовый файл BoryaCraft-2.2.0.jar устанавливается вместе с Fabric API. Не добавляйте отдельный borya.jar в mods.

house.csv содержит последовательность блоков для интерактивной модели. Координаты отсчитываются от входа при направлении на юг.
