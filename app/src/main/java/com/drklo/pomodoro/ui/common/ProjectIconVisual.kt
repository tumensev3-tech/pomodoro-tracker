package com.drklo.pomodoro.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.drklo.pomodoro.R
import com.drklo.pomodoro.data.model.ProjectIcon

private val SYMBOLS = mapOf(
    ProjectIcon.NONE to "—",
    ProjectIcon.COMPUTER to "💻",
    ProjectIcon.BOOK to "📚",
    ProjectIcon.STUDY to "🎓",
    ProjectIcon.COOKING to "🍳",
    ProjectIcon.HOME to "🏠",
    ProjectIcon.CAR to "🚗",
    ProjectIcon.TOOLS to "🔧",
    ProjectIcon.FITNESS to "🏃",
    ProjectIcon.WALK to "🚶",
    ProjectIcon.MUSIC to "🎵",
    ProjectIcon.SHOPPING to "🛒",
    ProjectIcon.COFFEE to "☕",
    ProjectIcon.CREATIVE to "🎨",
    ProjectIcon.PHONE to "📱",
    ProjectIcon.MEETING to "👥",
    ProjectIcon.WRITING to "✍️",
    ProjectIcon.EMAIL to "✉️",
    ProjectIcon.DOCUMENTS to "📄",
    ProjectIcon.MONEY to "💰",
    ProjectIcon.FAMILY to "👨‍👩‍👧",
    ProjectIcon.CHILDREN to "🧒",
    ProjectIcon.CLEANING to "🧹",
    ProjectIcon.LAUNDRY to "🧺",
    ProjectIcon.DISHES to "🍽️",
    ProjectIcon.GARDEN to "🌳",
    ProjectIcon.FOOD to "🍽",
    ProjectIcon.HEALTH to "❤️",
    ProjectIcon.MEDICINE to "💊",
    ProjectIcon.SLEEP to "😴",
    ProjectIcon.GAME to "🎮",
    ProjectIcon.TV to "📺",
    ProjectIcon.PHOTO to "📷",
    ProjectIcon.TRAVEL to "✈️",
    ProjectIcon.PET to "🐾",
    ProjectIcon.BICYCLE to "🚲",
    ProjectIcon.PLANTS to "🌱"
)

private val LABELS = mapOf(
    ProjectIcon.NONE to R.string.project_icon_none,
    ProjectIcon.COMPUTER to R.string.project_icon_computer,
    ProjectIcon.BOOK to R.string.project_icon_book,
    ProjectIcon.STUDY to R.string.project_icon_study,
    ProjectIcon.COOKING to R.string.project_icon_cooking,
    ProjectIcon.HOME to R.string.project_icon_home,
    ProjectIcon.CAR to R.string.project_icon_car,
    ProjectIcon.TOOLS to R.string.project_icon_tools,
    ProjectIcon.FITNESS to R.string.project_icon_fitness,
    ProjectIcon.WALK to R.string.project_icon_walk,
    ProjectIcon.MUSIC to R.string.project_icon_music,
    ProjectIcon.SHOPPING to R.string.project_icon_shopping,
    ProjectIcon.COFFEE to R.string.project_icon_coffee,
    ProjectIcon.CREATIVE to R.string.project_icon_creative,
    ProjectIcon.PHONE to R.string.project_icon_phone,
    ProjectIcon.MEETING to R.string.project_icon_meeting,
    ProjectIcon.WRITING to R.string.project_icon_writing,
    ProjectIcon.EMAIL to R.string.project_icon_email,
    ProjectIcon.DOCUMENTS to R.string.project_icon_documents,
    ProjectIcon.MONEY to R.string.project_icon_money,
    ProjectIcon.FAMILY to R.string.project_icon_family,
    ProjectIcon.CHILDREN to R.string.project_icon_children,
    ProjectIcon.CLEANING to R.string.project_icon_cleaning,
    ProjectIcon.LAUNDRY to R.string.project_icon_laundry,
    ProjectIcon.DISHES to R.string.project_icon_dishes,
    ProjectIcon.GARDEN to R.string.project_icon_garden,
    ProjectIcon.FOOD to R.string.project_icon_food,
    ProjectIcon.HEALTH to R.string.project_icon_health,
    ProjectIcon.MEDICINE to R.string.project_icon_medicine,
    ProjectIcon.SLEEP to R.string.project_icon_sleep,
    ProjectIcon.GAME to R.string.project_icon_game,
    ProjectIcon.TV to R.string.project_icon_tv,
    ProjectIcon.PHOTO to R.string.project_icon_photo,
    ProjectIcon.TRAVEL to R.string.project_icon_travel,
    ProjectIcon.PET to R.string.project_icon_pet,
    ProjectIcon.BICYCLE to R.string.project_icon_bicycle,
    ProjectIcon.PLANTS to R.string.project_icon_plants
)

fun ProjectIcon.symbol(): String = SYMBOLS.getValue(this)

@StringRes
fun ProjectIcon.labelRes(): Int = LABELS.getValue(this)

/** A single visual vocabulary for the picker, activity list, timer and phase-end dialog. */
internal data class ActivityIconStyle(val image: ImageVector, val color: Color)

internal fun ProjectIcon.activityStyle(): ActivityIconStyle = when (this) {
    ProjectIcon.NONE -> ActivityIconStyle(Icons.Rounded.Remove, Color(0xFF64748B))
    ProjectIcon.COMPUTER -> ActivityIconStyle(Icons.Rounded.Computer, Color(0xFF2563EB))
    ProjectIcon.BOOK -> ActivityIconStyle(Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF7C3AED))
    ProjectIcon.STUDY -> ActivityIconStyle(Icons.Rounded.School, Color(0xFF2563EB))
    ProjectIcon.COOKING -> ActivityIconStyle(Icons.Rounded.Restaurant, Color(0xFFD97706))
    ProjectIcon.HOME -> ActivityIconStyle(Icons.Rounded.Home, Color(0xFF0891B2))
    ProjectIcon.CAR -> ActivityIconStyle(Icons.Rounded.DirectionsCar, Color(0xFFDC2626))
    ProjectIcon.TOOLS -> ActivityIconStyle(Icons.Rounded.Build, Color(0xFF2563EB))
    ProjectIcon.FITNESS -> ActivityIconStyle(Icons.Rounded.FitnessCenter, Color(0xFF0F766E))
    ProjectIcon.WALK -> ActivityIconStyle(Icons.AutoMirrored.Rounded.DirectionsWalk, Color(0xFF0D9488))
    ProjectIcon.MUSIC -> ActivityIconStyle(Icons.Rounded.MusicNote, Color(0xFF7C3AED))
    ProjectIcon.SHOPPING -> ActivityIconStyle(Icons.Rounded.ShoppingCart, Color(0xFFD97706))
    ProjectIcon.COFFEE -> ActivityIconStyle(Icons.Rounded.LocalCafe, Color(0xFFA16207))
    ProjectIcon.CREATIVE -> ActivityIconStyle(Icons.Rounded.Palette, Color(0xFFDB2777))
    ProjectIcon.PHONE -> ActivityIconStyle(Icons.Rounded.Smartphone, Color(0xFF2563EB))
    ProjectIcon.MEETING -> ActivityIconStyle(Icons.Rounded.Groups, Color(0xFF4F46E5))
    ProjectIcon.WRITING -> ActivityIconStyle(Icons.Rounded.Edit, Color(0xFF7C3AED))
    ProjectIcon.EMAIL -> ActivityIconStyle(Icons.Rounded.Email, Color(0xFF0284C7))
    ProjectIcon.DOCUMENTS -> ActivityIconStyle(Icons.Rounded.Description, Color(0xFF2563EB))
    ProjectIcon.MONEY -> ActivityIconStyle(Icons.Rounded.Paid, Color(0xFF15803D))
    ProjectIcon.FAMILY -> ActivityIconStyle(Icons.Rounded.FamilyRestroom, Color(0xFFDB2777))
    ProjectIcon.CHILDREN -> ActivityIconStyle(Icons.Rounded.ChildCare, Color(0xFFD97706))
    ProjectIcon.CLEANING -> ActivityIconStyle(Icons.Rounded.CleaningServices, Color(0xFF0891B2))
    ProjectIcon.LAUNDRY -> ActivityIconStyle(Icons.Rounded.LocalLaundryService, Color(0xFF0284C7))
    ProjectIcon.DISHES -> ActivityIconStyle(Icons.Rounded.RestaurantMenu, Color(0xFFD97706))
    ProjectIcon.GARDEN -> ActivityIconStyle(Icons.Rounded.Yard, Color(0xFF15803D))
    ProjectIcon.FOOD -> ActivityIconStyle(Icons.Rounded.LunchDining, Color(0xFFEA580C))
    ProjectIcon.HEALTH -> ActivityIconStyle(Icons.Rounded.Favorite, Color(0xFFE11D48))
    ProjectIcon.MEDICINE -> ActivityIconStyle(Icons.Rounded.Medication, Color(0xFFDC2626))
    ProjectIcon.SLEEP -> ActivityIconStyle(Icons.Rounded.Bedtime, Color(0xFF4F46E5))
    ProjectIcon.GAME -> ActivityIconStyle(Icons.Rounded.SportsEsports, Color(0xFF7C3AED))
    ProjectIcon.TV -> ActivityIconStyle(Icons.Rounded.Tv, Color(0xFF2563EB))
    ProjectIcon.PHOTO -> ActivityIconStyle(Icons.Rounded.PhotoCamera, Color(0xFFDB2777))
    ProjectIcon.TRAVEL -> ActivityIconStyle(Icons.Rounded.Flight, Color(0xFF0284C7))
    ProjectIcon.PET -> ActivityIconStyle(Icons.Rounded.Pets, Color(0xFFA16207))
    ProjectIcon.BICYCLE -> ActivityIconStyle(Icons.AutoMirrored.Rounded.DirectionsBike, Color(0xFF0D9488))
    ProjectIcon.PLANTS -> ActivityIconStyle(Icons.Rounded.Grass, Color(0xFF15803D))
}

/**
 * The tint and soft background are independent of the project's timer color. This keeps the glyph
 * legible against light and dark themes and against all user-selected timer colors.
 */
@Composable
fun ActivityIcon(
    icon: ProjectIcon,
    size: Dp,
    modifier: Modifier = Modifier,
    announce: Boolean = false
) {
    val style = icon.activityStyle()
    val softBackground = androidx.compose.ui.graphics.lerp(Color.White, style.color, 0.10f)
    Box(
        modifier = modifier.size(size).background(softBackground, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = style.image,
            contentDescription = if (announce) stringResource(icon.labelRes()) else null,
            tint = style.color,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}
