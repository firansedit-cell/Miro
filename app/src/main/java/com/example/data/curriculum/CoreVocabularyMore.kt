package com.example.data.curriculum

import com.example.data.model.LessonCategory
import com.example.data.model.LessonItem

object CoreVocabularyMore {

    val animals: List<LessonItem> = listOf(
        LessonItem("ani_cat", LessonCategory.ANIMALS, "Cat", "kat", "cat", exampleSentence = "The cat sleeps by the sunny window."),
        LessonItem("ani_dog", LessonCategory.ANIMALS, "Dog", "dog", "dog", exampleSentence = "The dog loves going for morning walks."),
        LessonItem("ani_lion", LessonCategory.ANIMALS, "Lion", "lie-un", "lion", exampleSentence = "The lion rests under the shade of a tree."),
        LessonItem("ani_bird", LessonCategory.ANIMALS, "Bird", "burd", "bird", exampleSentence = "A small bird sings outside my window."),
        LessonItem("ani_fish", LessonCategory.ANIMALS, "Fish", "fish", "fish", exampleSentence = "Colorful fish swim in clear water."),
        LessonItem("ani_cow", LessonCategory.ANIMALS, "Cow", "kow", "cow"),
        LessonItem("ani_horse", LessonCategory.ANIMALS, "Horse", "hors", "horse"),
        LessonItem("ani_elephant", LessonCategory.ANIMALS, "Elephant", "el-e-fant", "elephant"),
        LessonItem("ani_giraffe", LessonCategory.ANIMALS, "Giraffe", "ji-raf", "giraffe"),
        LessonItem("ani_zebra", LessonCategory.ANIMALS, "Zebra", "zee-bra", "zebra"),
        LessonItem("ani_rabbit", LessonCategory.ANIMALS, "Rabbit", "rab-it", "rabbit"),
        LessonItem("ani_sheep", LessonCategory.ANIMALS, "Sheep", "sheep", "sheep")
    )

    val fruits: List<LessonItem> = listOf(
        LessonItem("fr_apple", LessonCategory.FRUITS, "Apple", "ap-ul", "apple", exampleSentence = "I eat a fresh apple every morning."),
        LessonItem("fr_banana", LessonCategory.FRUITS, "Banana", "ba-na-na", "banana", exampleSentence = "A banana is a quick, healthy snack."),
        LessonItem("fr_orange", LessonCategory.FRUITS, "Orange", "or-inj", "orange"),
        LessonItem("fr_mango", LessonCategory.FRUITS, "Mango", "man-go", "mango"),
        LessonItem("fr_papaya", LessonCategory.FRUITS, "Papaya", "pa-pie-ya", "mango"),
        LessonItem("fr_lemon", LessonCategory.FRUITS, "Lemon", "lem-un", "orange"),
        LessonItem("fr_grape", LessonCategory.FRUITS, "Grape", "grayp", "apple"),
        LessonItem("fr_avocado", LessonCategory.FRUITS, "Avocado", "a-vo-ca-do", "leaf")
    )

    val vegetables: List<LessonItem> = listOf(
        LessonItem("veg_carrot", LessonCategory.VEGETABLES, "Carrot", "kar-ut", "carrot"),
        LessonItem("veg_tomato", LessonCategory.VEGETABLES, "Tomato", "to-may-to", "apple"),
        LessonItem("veg_potato", LessonCategory.VEGETABLES, "Potato", "po-tay-to", "food"),
        LessonItem("veg_onion", LessonCategory.VEGETABLES, "Onion", "un-yun", "carrot"),
        LessonItem("veg_cabbage", LessonCategory.VEGETABLES, "Cabbage", "kab-ij", "leaf")
    )

    val foodAndDrink: List<LessonItem> = listOf(
        LessonItem("fd_water", LessonCategory.FOOD, "Water", "waw-ter", "water", exampleSentence = "Could I have a glass of water, please?"),
        LessonItem("fd_milk", LessonCategory.FOOD, "Milk", "milk", "cup"),
        LessonItem("fd_bread", LessonCategory.FOOD, "Bread", "bred", "bread", exampleSentence = "We bought warm bread from the bakery."),
        LessonItem("fd_rice", LessonCategory.FOOD, "Rice", "ryse", "food", exampleSentence = "Rice and vegetables make a simple meal."),
        LessonItem("fd_egg", LessonCategory.FOOD, "Egg", "eg", "egg"),
        LessonItem("fd_honey", LessonCategory.FOOD, "Honey", "hu-nee", "juice"),
        LessonItem("fd_tea", LessonCategory.FOOD, "Tea", "tee", "cup", exampleSentence = "Would you like coffee or tea?")
    )

    val objects: List<LessonItem> = listOf(
        LessonItem("obj_house", LessonCategory.EVERYDAY_OBJECTS, "House", "hows", "house", exampleSentence = "Our house is near a quiet park."),
        LessonItem("obj_chair", LessonCategory.EVERYDAY_OBJECTS, "Chair", "chair", "chair"),
        LessonItem("obj_table", LessonCategory.EVERYDAY_OBJECTS, "Table", "tay-bul", "chair"),
        LessonItem("obj_cup", LessonCategory.EVERYDAY_OBJECTS, "Cup", "kup", "cup"),
        LessonItem("obj_ball", LessonCategory.EVERYDAY_OBJECTS, "Ball", "bawl", "ball"),
        LessonItem("obj_umbrella", LessonCategory.EVERYDAY_OBJECTS, "Umbrella", "um-brel-a", "umbrella", exampleSentence = "Bring an umbrella if it looks rainy.")
    )

    val transportation: List<LessonItem> = listOf(
        LessonItem("tr_bus", LessonCategory.TRANSPORTATION, "Bus", "bus", "bus", exampleSentence = "The bus arrives every ten minutes."),
        LessonItem("tr_car", LessonCategory.TRANSPORTATION, "Car", "kar", "bus"),
        LessonItem("tr_bike", LessonCategory.TRANSPORTATION, "Bicycle", "bye-si-kul", "bike"),
        LessonItem("tr_plane", LessonCategory.TRANSPORTATION, "Airplane", "air-playn", "plane", exampleSentence = "The airplane landed right on schedule."),
        LessonItem("tr_boat", LessonCategory.TRANSPORTATION, "Boat", "bote", "boat")
    )

    val nature: List<LessonItem> = listOf(
        LessonItem("nat_sun", LessonCategory.NATURE, "Sun", "sun", "sun", exampleSentence = "The sun rises in the east."),
        LessonItem("nat_moon", LessonCategory.NATURE, "Moon", "moon", "moon"),
        LessonItem("nat_star", LessonCategory.NATURE, "Star", "star", "star"),
        LessonItem("nat_tree", LessonCategory.NATURE, "Tree", "tree", "tree"),
        LessonItem("nat_flower", LessonCategory.NATURE, "Flower", "flow-er", "flower"),
        LessonItem("nat_rain", LessonCategory.NATURE, "Rain", "rayn", "rain", exampleSentence = "I love listening to the rain outside."),
        LessonItem("nat_rainbow", LessonCategory.NATURE, "Rainbow", "rayn-bo", "rainbow"),
        LessonItem("nat_mountain", LessonCategory.NATURE, "Mountain", "mown-tin", "mountain")
    )

    val school: List<LessonItem> = listOf(
        LessonItem("sch_book", LessonCategory.SCHOOL, "Book", "book", "book", exampleSentence = "I finished reading a great book last night."),
        LessonItem("sch_pen", LessonCategory.SCHOOL, "Pen", "pen", "pen"),
        LessonItem("sch_pencil", LessonCategory.SCHOOL, "Pencil", "pen-sul", "pen"),
        LessonItem("sch_teacher", LessonCategory.SCHOOL, "Teacher", "tee-cher", "school", exampleSentence = "The teacher explained the rule clearly."),
        LessonItem("sch_student", LessonCategory.SCHOOL, "Student", "stoo-dent", "school"),
        LessonItem("sch_school", LessonCategory.SCHOOL, "School", "skool", "school")
    )

    val dailyWords: List<LessonItem> = listOf(
        LessonItem("voc_happy", LessonCategory.VOCABULARY, "Happy", "hap-ee", "smile", exampleSentence = "I'm happy to see you making progress."),
        LessonItem("voc_kind", LessonCategory.VOCABULARY, "Kind", "kynd", "heart", exampleSentence = "It was very kind of you to offer help."),
        LessonItem("voc_ready", LessonCategory.VOCABULARY, "Ready", "red-ee", "star", exampleSentence = "Are you ready for today's lesson?"),
        LessonItem("voc_music", LessonCategory.VOCABULARY, "Music", "myoo-zik", "music", exampleSentence = "Listening to music makes studying fun."),
        LessonItem("voc_idea", LessonCategory.VOCABULARY, "Idea", "eye-dee-a", "star", exampleSentence = "That's a brilliant idea!"),
        LessonItem("voc_clear", LessonCategory.VOCABULARY, "Clear", "kleer", "sun", exampleSentence = "Her explanation was simple and clear.")
    )

    val allLessons: List<LessonItem> =
        CoreVocabulary.greetings +
            CoreVocabulary.numbers +
            CoreVocabulary.colors +
            CoreVocabulary.family +
            CoreVocabulary.bodyParts +
            animals +
            fruits +
            vegetables +
            foodAndDrink +
            objects +
            transportation +
            nature +
            school +
            dailyWords
}
