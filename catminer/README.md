# Cat Miner (Forge 1.20.1)

Когда вы ломаете блок — превращаетесь в кота с анимацией царапанья.
Закончили ломать — возвращается ваш скин. Мод только клиентский.

## Как собрать
1. Нужны JDK 17 и IntelliJ IDEA.
2. Откройте папку проекта в IntelliJ как Gradle-проект
   (если нет gradle wrapper — скачайте Forge MDK 1.20.1-47.3.0 с files.minecraftforge.net
   и скопируйте из него папку `gradle/` и файлы `gradlew`, `gradlew.bat` сюда).
3. Дождитесь импорта и выполните: `./gradlew build`
4. Готовый мод: `build/libs/catminer-1.20.1-1.0.0.jar` → в папку `mods`.
   Для теста в игре: `./gradlew runClient`.

## Свои модель и текстура
Текстура: `src/main/resources/assets/catminer/textures/entity/cat.png` (64x32).
Модель — `CatModel.java`, анимация — метод `animate`.
