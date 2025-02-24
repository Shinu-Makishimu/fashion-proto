package com.example.fashionapp.data.model

enum class BodyType {
    TRIANGLE, OVAL, INVERTED_TRIANGLE, RECTANGLE
}

enum class EyeColor {
    HAZEL, AMBER, DARK_BROWN, GREEN, BLUE, GRAY
}

enum class HairColor {
    GREY, PLATINUM, BLONDE, CHESTNUT_BROWN, RED, CHOCOLATE_BROWN, BLACK
}

enum class ClothingSize {
    XS, S, M, L, XL, XXL, XXXL, XXXXL
}

data class UserAuth(
    val email: String,
    val password: String
)

data class PhysicalCharacteristics(
    val bodyType: BodyType,
    val eyeColor: EyeColor,
    val hairColor: HairColor,
    val height: Float,
    val weight: Float
)

data class ClothingSizes(
    val topsSize: ClothingSize,
    val bottomsSize: ClothingSize,
    val braSize: String
)

data class StyleFocus(
    val workFocus: Int,
    val freeTimeFocus: Int,
    val eveningFocus: Int,
    val budgetPreference: Int
)

data class StyleExclusions(
    val excludedStyles: List<String>,
    val excludedColors: List<String>
)

data class UserProfile(
    val email: String,
    val bodyType: BodyType,
    val eyeColor: EyeColor,
    val hairColor: HairColor,
    val height: Float,
    val weight: Float,
    val topsSize: ClothingSize,
    val bottomsSize: ClothingSize,
    val braSize: String,
    val workFocus: Int,
    val freeTimeFocus: Int,
    val eveningFocus: Int,
    val budgetPreference: Int,
    val excludedStyles: List<String>,
    val excludedColors: List<String>
)
