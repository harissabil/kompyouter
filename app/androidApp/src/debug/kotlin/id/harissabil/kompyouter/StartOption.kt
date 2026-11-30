package id.harissabil.kompyouter

import android.content.Intent
import id.harissabil.kompyouter.core.game.StartPoint
import id.harissabil.kompyouter.core.game.StartPoints

fun startOption(intent: Intent): StartPoint? = intent.getStringExtra("kompyouter.start")?.let(StartPoints::parse)
