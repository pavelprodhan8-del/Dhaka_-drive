package com.example.game

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import com.example.R

/**
 * Holds preloaded transparent RGBA photorealistic PNG vehicle sprites
 * so gameplay renders at smooth 60 FPS with zero per-frame decoding.
 */
class VehicleSpriteSheet(
    val showroomHatch: ImageBitmap,
    val showroomSedan: ImageBitmap,
    val showroomSuv: ImageBitmap,
    val showroomSuper: ImageBitmap,
    val playerSedanRear: ImageBitmap,
    val playerSuvRear: ImageBitmap,
    val playerSuperRear: ImageBitmap,
    val bdBus: ImageBitmap,
    val bdCng: ImageBitmap,
    val bdRickshaw: ImageBitmap,
    val bdTruck: ImageBitmap,
    val bdPolice: ImageBitmap,
    val bdMicro: ImageBitmap,
    val bdBike: ImageBitmap,
    val oncomingCar: ImageBitmap,
) {
    fun showroomSpriteFor(style: CarBodyStyle): ImageBitmap = when (style) {
        CarBodyStyle.HATCHBACK -> showroomHatch
        CarBodyStyle.SUV -> showroomSuv
        CarBodyStyle.COUPE, CarBodyStyle.SUPERCAR -> showroomSuper
        CarBodyStyle.SEDAN, CarBodyStyle.LUXURY -> showroomSedan
    }

    fun playerRearSpriteFor(style: CarBodyStyle): ImageBitmap = when (style) {
        CarBodyStyle.SUV -> playerSuvRear
        CarBodyStyle.COUPE, CarBodyStyle.SUPERCAR -> playerSuperRear
        else -> playerSedanRear
    }

    fun trafficSpriteFor(type: TrafficType, isOncoming: Boolean): ImageBitmap = when {
        isOncoming && type == TrafficType.PRIVATE_CAR -> oncomingCar
        else -> when (type) {
            TrafficType.BUS -> bdBus
            TrafficType.TRUCK -> bdTruck
            TrafficType.CNG -> bdCng
            TrafficType.RICKSHAW -> bdRickshaw
            TrafficType.MOTORCYCLE -> bdBike
            TrafficType.POLICE -> bdPolice
            TrafficType.MICROBUS -> bdMicro
            TrafficType.PRIVATE_CAR -> playerSedanRear
        }
    }
}

@Composable
fun rememberVehicleSprites(context: Context): VehicleSpriteSheet {
    val res = context.resources
    return remember(res) {
        VehicleSpriteSheet(
            showroomHatch = ImageBitmap.imageResource(res, R.drawable.spr_showroom_hatch),
            showroomSedan = ImageBitmap.imageResource(res, R.drawable.spr_showroom_sedan),
            showroomSuv = ImageBitmap.imageResource(res, R.drawable.spr_showroom_suv),
            showroomSuper = ImageBitmap.imageResource(res, R.drawable.spr_showroom_super),
            playerSedanRear = ImageBitmap.imageResource(res, R.drawable.spr_player_sedan_rear),
            playerSuvRear = ImageBitmap.imageResource(res, R.drawable.spr_player_suv_rear),
            playerSuperRear = ImageBitmap.imageResource(res, R.drawable.spr_player_super_rear),
            bdBus = ImageBitmap.imageResource(res, R.drawable.spr_bd_bus),
            bdCng = ImageBitmap.imageResource(res, R.drawable.spr_bd_cng),
            bdRickshaw = ImageBitmap.imageResource(res, R.drawable.spr_bd_rickshaw),
            bdTruck = ImageBitmap.imageResource(res, R.drawable.spr_bd_truck),
            bdPolice = ImageBitmap.imageResource(res, R.drawable.spr_bd_police),
            bdMicro = ImageBitmap.imageResource(res, R.drawable.spr_bd_micro),
            bdBike = ImageBitmap.imageResource(res, R.drawable.spr_bd_bike),
            oncomingCar = ImageBitmap.imageResource(res, R.drawable.spr_oncoming_car),
        )
    }
}
