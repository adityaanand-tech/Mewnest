package com.mewnest.pet.art

import androidx.compose.ui.graphics.Color

enum class PetSpecies(val label: String) {
    CAT("Cat"),
    DOG("Dog")
}

enum class EarStyle {
    CAT,
    DOG_POINTED,
    DOG_FLOPPY,
    DOG_BUTTON
}

enum class TailStyle {
    CAT,
    DOG_CURL,
    DOG_WAG
}

enum class MarkingStyle {
    NONE,
    TABBY,
    SPOTS,
    PUG_MASK
}

/**
 * Complete visual preset for one of the 10 cats or 10 dogs.
 */
data class PetPreset(
    val id: String,
    val displayName: String,
    val species: PetSpecies,
    val defaultPetName: String,
    val palette: PetPalette,
    val earStyle: EarStyle,
    val tailStyle: TailStyle,
    val markingStyle: MarkingStyle,
    val showMuzzlePatch: Boolean = true,
    val showCollar: Boolean = false
)

/**
 * Catalog of all 20 unlocked pet presets (10 cats and 10 dogs).
 */
object PetCatalog {

    val cats: List<PetPreset> = listOf(
        PetPreset(
            id = "cat_tabby_grey",
            displayName = "Grey Tabby",
            species = PetSpecies.CAT,
            defaultPetName = "Meow",
            palette = PetPalette(
                fur = Color(0xFF838996),
                belly = Color(0xFFFFFFFF),
                outline = Color(0xFF2D2A32),
                cheeks = Color(0xFFF29CA3),
                accent = Color(0xFFFFD166),
                marking = Color(0xFF474C57),
                eyeIris = Color(0xFF3E3B46),
                nose = Color(0xFFF28B96)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.TABBY,
            showMuzzlePatch = true
        ),
        PetPreset(
            id = "cat_tabby_ginger",
            displayName = "Ginger Tabby",
            species = PetSpecies.CAT,
            defaultPetName = "Mew",
            palette = DefaultCatPalette,
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.TABBY,
            showMuzzlePatch = true,
            showCollar = true
        ),
        PetPreset(
            id = "cat_tuxedo",
            displayName = "Tuxedo",
            species = PetSpecies.CAT,
            defaultPetName = "Oreo",
            palette = PetPalette(
                fur = Color(0xFF363A44),
                belly = Color(0xFFFFFFFF),
                outline = Color(0xFF1E1D24),
                cheeks = Color(0xFFF29CA3),
                accent = Color(0xFFFFD166),
                marking = Color(0xFF363A44),
                eyeIris = Color(0xFF4CAF50),
                nose = Color(0xFFF28B96)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = true,
            showCollar = true
        ),
        PetPreset(
            id = "cat_calico",
            displayName = "Calico",
            species = PetSpecies.CAT,
            defaultPetName = "Patches",
            palette = PetPalette(
                fur = Color(0xFFFFF8EE),
                belly = Color(0xFFFFFFFF),
                outline = Color(0xFF3B2A20),
                cheeks = Color(0xFFF29CA3),
                accent = Color(0xFFFFD166),
                marking = Color(0xFFE68A4C),
                eyeIris = Color(0xFF5A4332),
                nose = Color(0xFFF28B96)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.SPOTS,
            showMuzzlePatch = false
        ),
        PetPreset(
            id = "cat_siamese",
            displayName = "Siamese",
            species = PetSpecies.CAT,
            defaultPetName = "Mochi",
            palette = PetPalette(
                fur = Color(0xFFF3E4D0),
                belly = Color(0xFFFFFBF4),
                outline = Color(0xFF3E2B22),
                cheeks = Color(0xFFF29CA3),
                accent = Color(0xFF74B9FF),
                marking = Color(0xFF6B4B3A),
                eyeIris = Color(0xFF4FA8E8),
                nose = Color(0xFF5C4033)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.PUG_MASK,
            showMuzzlePatch = false,
            showCollar = true
        ),
        PetPreset(
            id = "cat_russian_blue",
            displayName = "Russian Blue",
            species = PetSpecies.CAT,
            defaultPetName = "Luna",
            palette = PetPalette(
                fur = Color(0xFF8FA2B8),
                belly = Color(0xFFE3ECF5),
                outline = Color(0xFF2B3442),
                cheeks = Color(0xFFF29CA3),
                accent = Color(0xFF7AD3C6),
                marking = Color(0xFF63768D),
                eyeIris = Color(0xFF66BB6A),
                nose = Color(0xFF58697E)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = true
        ),
        PetPreset(
            id = "cat_ragdoll",
            displayName = "Ragdoll",
            species = PetSpecies.CAT,
            defaultPetName = "Cloud",
            palette = PetPalette(
                fur = Color(0xFFFAF2E8),
                belly = Color(0xFFFFFFFF),
                outline = Color(0xFF463932),
                cheeks = Color(0xFFF4A2A8),
                accent = Color(0xFFFFD166),
                marking = Color(0xFF917A6D),
                eyeIris = Color(0xFF5AB4EB),
                nose = Color(0xFFF09098)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.PUG_MASK,
            showMuzzlePatch = false
        ),
        PetPreset(
            id = "cat_bengal",
            displayName = "Bengal",
            species = PetSpecies.CAT,
            defaultPetName = "Leo",
            palette = PetPalette(
                fur = Color(0xFFE6AC5B),
                belly = Color(0xFFFFF4DE),
                outline = Color(0xFF3E2817),
                cheeks = Color(0xFFF08080),
                accent = Color(0xFFFFD166),
                marking = Color(0xFF7A471E),
                eyeIris = Color(0xFF5C8D3E),
                nose = Color(0xFFD97C6A)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.SPOTS,
            showMuzzlePatch = true
        ),
        PetPreset(
            id = "cat_void",
            displayName = "Midnight Cat",
            species = PetSpecies.CAT,
            defaultPetName = "Salem",
            palette = PetPalette(
                fur = Color(0xFF2E2A38),
                belly = Color(0xFF474156),
                outline = Color(0xFF15131B),
                cheeks = Color(0xFFE88695),
                accent = Color(0xFFFFD166),
                marking = Color(0xFF1E1B26),
                eyeIris = Color(0xFFFFCA3A),
                nose = Color(0xFFE88695)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = false,
            showCollar = true
        ),
        PetPreset(
            id = "cat_persian",
            displayName = "Snow Persian",
            species = PetSpecies.CAT,
            defaultPetName = "Pearl",
            palette = PetPalette(
                fur = Color(0xFFFFFFFF),
                belly = Color(0xFFFFF7F0),
                outline = Color(0xFF4A3A35),
                cheeks = Color(0xFFF7A1A7),
                accent = Color(0xFFF4B183),
                marking = Color(0xFFE8DDD6),
                eyeIris = Color(0xFF5CB8E4),
                nose = Color(0xFFF58E97)
            ),
            earStyle = EarStyle.CAT,
            tailStyle = TailStyle.CAT,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = false,
            showCollar = true
        )
    )

    val dogs: List<PetPreset> = listOf(
        PetPreset(
            id = "dog_shiba",
            displayName = "Shiba Inu",
            species = PetSpecies.DOG,
            defaultPetName = "Biscuit",
            palette = PetPalette(
                fur = Color(0xFFE59148),
                belly = Color(0xFFFFF7EB),
                outline = Color(0xFF3B281B),
                cheeks = Color(0xFFF28B8B),
                accent = Color(0xFF74B9FF),
                marking = Color(0xFFC46C28),
                eyeIris = Color(0xFF3B281B),
                nose = Color(0xFF3B281B)
            ),
            earStyle = EarStyle.DOG_POINTED,
            tailStyle = TailStyle.DOG_CURL,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = true,
            showCollar = true
        ),
        PetPreset(
            id = "dog_corgi",
            displayName = "Corgi",
            species = PetSpecies.DOG,
            defaultPetName = "Waffles",
            palette = PetPalette(
                fur = Color(0xFFEDA655),
                belly = Color(0xFFFFFFFF),
                outline = Color(0xFF3E291C),
                cheeks = Color(0xFFF29292),
                accent = Color(0xFFFFD166),
                marking = Color(0xFFD18232),
                eyeIris = Color(0xFF3E291C),
                nose = Color(0xFF3E291C)
            ),
            earStyle = EarStyle.DOG_POINTED,
            tailStyle = TailStyle.DOG_CURL,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = true
        ),
        PetPreset(
            id = "dog_golden",
            displayName = "Golden Pup",
            species = PetSpecies.DOG,
            defaultPetName = "Sunny",
            palette = PetPalette(
                fur = Color(0xFFF3C36B),
                belly = Color(0xFFFFF4DC),
                outline = Color(0xFF422E1E),
                cheeks = Color(0xFFF29696),
                accent = Color(0xFFEF6F6C),
                marking = Color(0xFFD9A348),
                eyeIris = Color(0xFF422E1E),
                nose = Color(0xFF3B281E)
            ),
            earStyle = EarStyle.DOG_FLOPPY,
            tailStyle = TailStyle.DOG_WAG,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = true,
            showCollar = true
        ),
        PetPreset(
            id = "dog_husky",
            displayName = "Husky",
            species = PetSpecies.DOG,
            defaultPetName = "Koda",
            palette = PetPalette(
                fur = Color(0xFF758294),
                belly = Color(0xFFFFFFFF),
                outline = Color(0xFF252B36),
                cheeks = Color(0xFFF098A0),
                accent = Color(0xFF6EC6FF),
                marking = Color(0xFF4A5463),
                eyeIris = Color(0xFF5BC0F8),
                nose = Color(0xFF252B36)
            ),
            earStyle = EarStyle.DOG_POINTED,
            tailStyle = TailStyle.DOG_CURL,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = true
        ),
        PetPreset(
            id = "dog_beagle",
            displayName = "Beagle",
            species = PetSpecies.DOG,
            defaultPetName = "Bagel",
            palette = PetPalette(
                fur = Color(0xFFD28B52),
                belly = Color(0xFFFFFAF2),
                outline = Color(0xFF3A271C),
                cheeks = Color(0xFFF29595),
                accent = Color(0xFFFFD166),
                marking = Color(0xFF53392A),
                eyeIris = Color(0xFF3A271C),
                nose = Color(0xFF3A271C)
            ),
            earStyle = EarStyle.DOG_FLOPPY,
            tailStyle = TailStyle.DOG_WAG,
            markingStyle = MarkingStyle.SPOTS,
            showMuzzlePatch = true
        ),
        PetPreset(
            id = "dog_pug",
            displayName = "Pug",
            species = PetSpecies.DOG,
            defaultPetName = "Pudge",
            palette = PetPalette(
                fur = Color(0xFFE7CFAF),
                belly = Color(0xFFF7EAD7),
                outline = Color(0xFF322925),
                cheeks = Color(0xFFF29595),
                accent = Color(0xFFF08080),
                marking = Color(0xFF463B36),
                eyeIris = Color(0xFF322925),
                nose = Color(0xFF2A2320)
            ),
            earStyle = EarStyle.DOG_BUTTON,
            tailStyle = TailStyle.DOG_CURL,
            markingStyle = MarkingStyle.PUG_MASK,
            showMuzzlePatch = false,
            showCollar = true
        ),
        PetPreset(
            id = "dog_dalmatian",
            displayName = "Dalmatian",
            species = PetSpecies.DOG,
            defaultPetName = "Pepper",
            palette = PetPalette(
                fur = Color(0xFFFFFFFF),
                belly = Color(0xFFF9F7F4),
                outline = Color(0xFF2A2729),
                cheeks = Color(0xFFF29696),
                accent = Color(0xFFF06565),
                marking = Color(0xFF2A2729),
                eyeIris = Color(0xFF2A2729),
                nose = Color(0xFF2A2729)
            ),
            earStyle = EarStyle.DOG_FLOPPY,
            tailStyle = TailStyle.DOG_WAG,
            markingStyle = MarkingStyle.SPOTS,
            showMuzzlePatch = false,
            showCollar = true
        ),
        PetPreset(
            id = "dog_frenchie",
            displayName = "Frenchie",
            species = PetSpecies.DOG,
            defaultPetName = "Louie",
            palette = PetPalette(
                fur = Color(0xFFEEDEC9),
                belly = Color(0xFFFFF8EE),
                outline = Color(0xFF362E2B),
                cheeks = Color(0xFFF29898),
                accent = Color(0xFF81C784),
                marking = Color(0xFF5D524D),
                eyeIris = Color(0xFF362E2B),
                nose = Color(0xFF362E2B)
            ),
            earStyle = EarStyle.DOG_BUTTON,
            tailStyle = TailStyle.DOG_CURL,
            markingStyle = MarkingStyle.PUG_MASK,
            showMuzzlePatch = false
        ),
        PetPreset(
            id = "dog_choco_lab",
            displayName = "Choco Lab",
            species = PetSpecies.DOG,
            defaultPetName = "Cocoa",
            palette = PetPalette(
                fur = Color(0xFF85553B),
                belly = Color(0xFFB37E5F),
                outline = Color(0xFF311D13),
                cheeks = Color(0xFFE68A8A),
                accent = Color(0xFFFFD166),
                marking = Color(0xFF5D3926),
                eyeIris = Color(0xFF311D13),
                nose = Color(0xFF291810)
            ),
            earStyle = EarStyle.DOG_FLOPPY,
            tailStyle = TailStyle.DOG_WAG,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = false,
            showCollar = true
        ),
        PetPreset(
            id = "dog_samoyed",
            displayName = "Samoyed",
            species = PetSpecies.DOG,
            defaultPetName = "Marshmallow",
            palette = PetPalette(
                fur = Color(0xFFFFFFFF),
                belly = Color(0xFFFFFBF6),
                outline = Color(0xFF3C3330),
                cheeks = Color(0xFFF5A3A3),
                accent = Color(0xFF74B9FF),
                marking = Color(0xFFEBE4DE),
                eyeIris = Color(0xFF3C3330),
                nose = Color(0xFF3C3330)
            ),
            earStyle = EarStyle.DOG_POINTED,
            tailStyle = TailStyle.DOG_CURL,
            markingStyle = MarkingStyle.NONE,
            showMuzzlePatch = false,
            showCollar = true
        )
    )

    val allPresets: List<PetPreset> = cats + dogs

    fun byId(id: String?): PetPreset =
        allPresets.firstOrNull { it.id == id } ?: cats.first()
}
