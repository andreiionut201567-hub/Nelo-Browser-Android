package com.nelo.browser

import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.content.ContextCompat

/**
 * Animațiile mascotei Nelo sunt WebP animat cu fundal transparent (desenate vectorial),
 * deci arată la fel pe tema deschisă și pe cea întunecată. tile = se afișează pe un fundal rotunjit.
 */
enum class Mascot(val res: Int, val tile: Boolean = false) {
    WELCOME(R.drawable.nelo_a_welcome),
    SEARCHING(R.drawable.nelo_a_searching),
    TURBO(R.drawable.nelo_a_turbo),
    ULTRA(R.drawable.nelo_a_ultra),
    PRIVACY(R.drawable.nelo_a_privacy),
    OFFLINE(R.drawable.nelo_a_offline),
    IDLE(R.drawable.nelo_a_idle),
    SETTINGS(R.drawable.nelo_a_settings, true),
    LANGUAGE(R.drawable.nelo_a_language, true),
    SEARCH(R.drawable.nelo_a_search, true),
    SECURITY(R.drawable.nelo_a_security, true),
    ADBLOCK(R.drawable.nelo_a_adblock, true),
    KID(R.drawable.nelo_a_kid, true),
    ADULT(R.drawable.nelo_a_adult, true),
    FONT(R.drawable.nelo_a_font, true),
    INCOGNITO(R.drawable.nelo_a_incognito, true),
    LOCK(R.drawable.nelo_a_lock, true),
    RISK(R.drawable.nelo_a_risk, true),
    MALWARE(R.drawable.nelo_a_malware, true),
    GROUPS(R.drawable.nelo_a_groups, true),
    DOWNLOAD(R.drawable.nelo_a_download, true),
    TRANSLATE(R.drawable.nelo_a_translate, true),
    POSITION(R.drawable.nelo_a_position, true),
    ONB1(R.drawable.nelo_a_onb1),
    ONB2(R.drawable.nelo_a_onb2),
    ONB3(R.drawable.nelo_a_onb3),
    ONB4(R.drawable.nelo_a_onb4),
    ONB5(R.drawable.nelo_a_onb5)
}

class MascotView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    FrameLayout(context, attrs) {

    private val front = ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
    private val back = ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER; alpha = 0f }
    private var current: Mascot? = null
    private var tileOn = false

    var tileRadius: Float = 0f
        set(v) { field = v; refreshTile() }

    init {
        attrs?.let {
            val a = context.obtainStyledAttributes(it, R.styleable.MascotView)
            tileRadius = a.getDimension(R.styleable.MascotView_mascotRadius, 0f)
            a.recycle()
        }
        addView(back, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(front, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    private fun refreshTile() {
        background = if (tileOn && tileRadius > 0f) {
            GradientDrawable().apply {
                setColor(ContextCompat.getColor(context, R.color.surface))
                cornerRadius = tileRadius
            }
        } else null
    }

    private fun load(m: Mascot): Drawable? = try {
        val d = ImageDecoder.decodeDrawable(ImageDecoder.createSource(resources, m.res))
        if (d is AnimatedImageDrawable) d.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
        d
    } catch (e: Exception) {
        null
    }

    fun play(m: Mascot) {
        if (m == current) return
        current = m
        tileOn = m.tile
        refreshTile()
        val d = load(m) ?: return
        val old = front.drawable
        front.animate().cancel()
        back.animate().cancel()
        (back.drawable as? AnimatedImageDrawable)?.stop()
        front.setImageDrawable(d)
        back.setImageDrawable(old)
        back.alpha = if (old != null) 1f else 0f
        front.alpha = 0f
        (d as? AnimatedImageDrawable)?.start()
        // Trecere estompată între animații.
        front.animate().alpha(1f).setDuration(280).start()
        if (old != null) {
            back.animate().alpha(0f).setDuration(280).withEndAction {
                (back.drawable as? AnimatedImageDrawable)?.stop()
                back.setImageDrawable(null)
            }.start()
        }
    }

    /** Repornește animația (după ce ecranul a fost oprit). */
    fun replay(m: Mascot) {
        current = null
        play(m)
    }

    fun stop() {
        current = null
        front.animate().cancel()
        back.animate().cancel()
        (front.drawable as? AnimatedImageDrawable)?.stop()
        (back.drawable as? AnimatedImageDrawable)?.stop()
        front.setImageDrawable(null)
        back.setImageDrawable(null)
        front.alpha = 1f
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }
}
