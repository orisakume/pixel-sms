package com.pixelsms.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.LruCache;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Picture;
import android.graphics.RadialGradient;
import android.os.SystemClock;
import android.graphics.Shader;
import android.view.View;
import java.util.Random;

final class Landscape extends View {
    private static final LruCache<SceneKey, Picture> STATIC_SCENES = new LruCache<>(32);
    private static final LruCache<SceneKey, Bitmap> BACKDROPS = new LruCache<>(8 * 1024 * 1024) {
        @Override protected int sizeOf(SceneKey key, Bitmap bitmap) { return bitmap.getAllocationByteCount(); }
    };
    private static final LruCache<Integer, Bitmap> FESTIVAL_PHOTOS = new LruCache<>(10 * 1024 * 1024) {
        @Override protected int sizeOf(Integer resource, Bitmap bitmap) { return bitmap.getAllocationByteCount(); }
    };
    private static final java.util.concurrent.Executor PHOTO_DECODER =
        java.util.concurrent.Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "pixel-wallpaper-decoder");
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        });
    private record SceneKey(int style, boolean daylight, boolean preserveAspect, int width, int height) {}

    private Picture scene;
    private Bitmap backdrop;
    private Bitmap photoBitmap;
    private int photoCacheKey;
    private int requestedPhotoKey;
    private int failedPhotoKey;
    private final int photoResource;
    private final RectF photoBounds = new RectF();
    private final RectF artBounds = new RectF(0, 0, 360, 520);
    private final float[][] diwaliEmbers = new float[4][44];
    private final int[] diwaliCounts = new int[4];
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int style;
    private final boolean motion, daylight, preserveAspect, particlesOnly;
    private final boolean festivalArtwork, amoled;
    private boolean shrinePreview;
    private ShrineScene.Canopy shrineCanopy;
    private final NightSkyMotion nightSky;
    private final long started = SystemClock.uptimeMillis();
    private float rippleX, rippleY;
    private long touched = -1000;
    private static final int[][] SKIES = {
        {0xff1b1436, 0xff503073, 0xffe480a9, 0xff261733},
        {0xff273457, 0xff697bb1, 0xffebb5c6, 0xff192f45},
        {0xff281952, 0xff774f9d, 0xfff5a6bf, 0xff39204e},
        {0xff391832, 0xffa43a47, 0xffffa356, 0xff471d31},
        {0xff0e2934, 0xff24505c, 0xffa7bac5, 0xff132b36},
        {0xff246bab, 0xff79b9de, 0xffffd39e, 0xff215075},
        {0xff382354, 0xff8f4754, 0xffffad72, 0xff452638},
        {0xff493a7d, 0xff9464a9, 0xfffac29a, 0xff734962},
        {0xff22152e, 0xff5f3c67, 0xffc77859, 0xff352b40}
    };

    private static final int[][] LIGHT_SKIES = {
        {0xffddd2f8, 0xffa997da, 0xffffccd7, 0xff7866a0},
        {0xffd2ebfa, 0xff8fb8d5, 0xffffe2cb, 0xff6086a8},
        {0xfff6d9ed, 0xffc49ad4, 0xffffd1ca, 0xff906d9c},
        {0xffffe2bc, 0xffe69b72, 0xffffb771, 0xffa45659},
        {0xffe3f4f4, 0xffaacccd, 0xffe2f1f9, 0xff698c92},
        {0xffc8ebff, 0xff79bfdf, 0xffffd58c, 0xff528fb0},
        {0xffffe2c7, 0xffdf956d, 0xffffb775, 0xff996670},
        {0xfff5dcee, 0xffc695cf, 0xffffcd9c, 0xff8571a4},
        {0xffede1f5, 0xffd2a1c5, 0xffffc88e, 0xff886483}
    };

    Landscape(Context context, int style, boolean daylight, boolean motion) {
        this(context, style, daylight, motion, false);
    }

    Landscape(Context context, int style, boolean daylight, boolean motion, boolean preserveAspect) {
        this(context, style, daylight, motion, preserveAspect, false, false);
    }

    Landscape(Context context, int style, boolean daylight, boolean motion, boolean preserveAspect,
              boolean particlesOnly, boolean amoled) {
        super(context);
        int festiveResource = FestivalWallpaper.resource(style);
        festivalArtwork = festiveResource != 0;
        this.amoled = amoled;
        photoResource = festivalArtwork ? festiveResource : switch (style) {
            case SeasonalThemes.SPRING -> R.drawable.wallpaper_spring;
            case SeasonalThemes.SUMMER -> R.drawable.wallpaper_summer;
            case SeasonalThemes.MONSOON -> R.drawable.wallpaper_monsoon;
            case SeasonalThemes.AUTUMN -> R.drawable.wallpaper_autumn;
            case SeasonalThemes.DEW -> R.drawable.wallpaper_dew;
            case SeasonalThemes.WINTER -> daylight ? R.drawable.wallpaper_winter : R.drawable.wallpaper_winter_night;
            case WorldThemes.JAPANESE_SHRINE -> R.drawable.wallpaper_japanese_shrine;
            case WorldThemes.OLD_LONDON -> daylight ? R.drawable.wallpaper_old_london_light : R.drawable.wallpaper_old_london;
            case WorldThemes.MANGA -> R.drawable.wallpaper_manga;
            default -> 0;
        };
        this.preserveAspect = preserveAspect && style != WorldThemes.JAPANESE_SHRINE;
        this.particlesOnly = particlesOnly;
        this.style = style == LunarNewYear.SCENE || WorldThemes.includes(style) ||
            style >= 0 && style <= SeasonalThemes.WINTER ? style : 1;
        this.daylight = daylight;
        if (festivalArtwork) {
            bitmapPaint.setColorFilter(FestivalWallpaper.modeFilter(daylight, amoled));
        } else if (daylight && photoResource != 0 && style != WorldThemes.OLD_LONDON && style != WorldThemes.MANGA) {
            ColorMatrix color = new ColorMatrix();
            color.setSaturation(1.16f);
            bitmapPaint.setColorFilter(new ColorMatrixColorFilter(color));
        }
        this.motion = motion && android.animation.ValueAnimator.areAnimatorsEnabled();
        nightSky = this.motion && this.style <= 1 ? new NightSkyMotion(this.style, daylight, started) : null;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void enableShrinePreview() {
        shrinePreview = true;
    }

    @Override protected void onDraw(Canvas canvas) {
        if (getHeight() == 0 || getWidth() == 0) return;
        long now = SystemClock.uptimeMillis();
        float seconds = (now - started) / 1000f;
        boolean shrine = style == WorldThemes.JAPANESE_SHRINE;
        boolean photoDrawn = !particlesOnly && photoResource != 0 && drawFestivalPhoto(canvas, seconds);
        if (!photoDrawn && requestedPhotoKey != 0) {
            canvas.drawColor(daylight ? 0xffece4ee : 0xff17121f);
            return;
        }
        canvas.save();
        float scale = coverScale();
        if (shrine || style == WorldThemes.OLD_LONDON) {
            float width = portraitArtWidth();
            canvas.translate((getWidth() - width) / 2, 0);
            canvas.scale(width / 360f, getHeight() / 520f);
        } else if (preserveAspect) {
            canvas.translate((getWidth() - 360 * scale) / 2, (getHeight() - 520 * scale) * .45f);
            canvas.scale(scale, scale);
        } else canvas.scale(getWidth() / 360f, getHeight() / 520f);
        if (!particlesOnly && !photoDrawn) drawBackdrop(canvas);
        if (shrine && !motion && !particlesOnly && (shrinePreview || getHeight() >= dpForPhoto(160))) {
            float time = shrinePreview ? 12 * 3600 : java.time.LocalTime.now().toSecondOfDay();
            ShrineScene.visitors(canvas, paint, 0, ShrineScene.journey(time));
        }
        boolean hasParticles = style >= 2;
        if (hasParticles && motion) {
            if (style == WorldThemes.JAPANESE_SHRINE) ShrineScene.motion(canvas, paint, seconds, shrinePreview);
            else if (WorldThemes.includes(style)) WorldThemes.motion(canvas, paint, style, seconds);
            else if (SeasonalThemes.includes(style)) SeasonalMotion.draw(canvas, paint, style, seconds);
            else if (NewFestival.includes(style)) FestivalScenes.motion(canvas, paint, style, seconds);
            else particles(canvas, seconds);
        }
        long skyDelay = nightSky == null ? -1 : nightSky.draw(canvas, now,
            aspectCorrection());
        float sinceTouch = (now - touched) / 1000f;
        if (motion && sinceTouch < .7f) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            paint.setColor(Color.argb((int) (135 * (1 - sinceTouch / .7f)), 255, 218, 172));
            canvas.drawCircle(rippleX, rippleY, 6 + sinceTouch * 72, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        canvas.restore();
        if (motion && isShown() && getWindowVisibility() == VISIBLE) {
            if (sinceTouch < .7f || skyDelay == 0) postInvalidateOnAnimation();
            else if (hasParticles) SceneAnimationClock.request(this);
            else if (skyDelay > 0) postInvalidateDelayed(skyDelay);
        }
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        scene = null;
        backdrop = null;
    }

    private float coverScale() {
        return Math.max(getWidth() / 360f, getHeight() / 520f);
    }

    private float aspectCorrection() {
        return preserveAspect ? 1f : getWidth() * 520f / (getHeight() * 360f);
    }

    private float portraitArtWidth() {
        return Math.min(getWidth(), getHeight() * .72f);
    }

    private boolean drawFestivalPhoto(Canvas canvas, float seconds) {
        boolean thumbnail = getHeight() < dpForPhoto(200) && getWidth() < dpForPhoto(320);
        int key = thumbnail ? -photoResource : photoResource;
        if (photoCacheKey != key || photoBitmap == null) {
            photoBitmap = FESTIVAL_PHOTOS.get(key);
            photoCacheKey = key;
        }
        if (photoBitmap == null) {
            if (failedPhotoKey == key) return false;
            if (canvas.isHardwareAccelerated()) {
                if (requestedPhotoKey != key) requestPhoto(key, thumbnail);
                return false;
            }
            photoBitmap = decodePhoto(getResources(), photoResource, key, thumbnail);
            if (photoBitmap == null) return false;
        }
        Bitmap photo = photoBitmap;
        boolean shrinePhoto = style == WorldThemes.JAPANESE_SHRINE;
        if (shrinePhoto || style == WorldThemes.OLD_LONDON) {
            if (!shrinePreview && !motion && getHeight() < dpForPhoto(160)) {
                float height = getWidth() * (float) photo.getHeight() / photo.getWidth();
                if (height > getHeight()) {
                    float top = (getHeight() - height) * (shrinePhoto ? .36f : .52f);
                    photoBounds.set(0, top, getWidth(), top + height);
                    canvas.drawBitmap(photo, null, photoBounds, bitmapPaint);
                    return true;
                }
            }
            float width = portraitArtWidth();
            float left = (getWidth() - width) / 2;
            if (left > 0) {
                canvas.drawColor(shrinePhoto ? (daylight ? 0xff574943 : 0xff22272c) :
                    daylight ? 0xffc9e3f4 : 0xff15253a);
                photoBounds.set(0, 0, getWidth(), getHeight());
                bitmapPaint.setAlpha(90);
                canvas.drawBitmap(photo, null, photoBounds, bitmapPaint);
                bitmapPaint.setAlpha(255);
            }
            canvas.save();
            canvas.translate(left, 0);
            canvas.scale(width / 360f, getHeight() / 520f);
            if (motion && shrinePhoto) {
                if (shrineCanopy == null) shrineCanopy = new ShrineScene.Canopy();
                shrineCanopy.draw(canvas, photo, bitmapPaint, seconds);
            } else {
                canvas.drawBitmap(photo, null, artBounds, bitmapPaint);
            }
            canvas.restore();
            return true;
        }
        float horizontal = getWidth() / (float) photo.getWidth();
        float vertical = getHeight() / (float) photo.getHeight();
        // On wide screens, keep the top and bottom artwork in view.
        boolean fit = preserveAspect && getHeight() >= getWidth() * .55f && horizontal > vertical;
        float scale = fit ? vertical : Math.max(horizontal, vertical);
        float width = photo.getWidth() * scale, height = photo.getHeight() * scale;
        float left = (getWidth() - width) / 2;
        float top = getHeight() < dpForPhoto(430) ? getHeight() - height : (getHeight() - height) / 2;
        if (fit) canvas.drawColor(festivalArtwork ? FestivalWallpaper.marginColor(daylight, amoled) :
            daylight ? 0xfff8ebe5 : 0xff1a102d);
        photoBounds.set(left, top, left + width, top + height);
        canvas.drawBitmap(photo, null, photoBounds, bitmapPaint);
        return true;
    }

    private void requestPhoto(int key, boolean thumbnail) {
        requestedPhotoKey = key;
        var target = new java.lang.ref.WeakReference<>(this);
        var resources = getResources();
        int artwork = photoResource;
        PHOTO_DECODER.execute(() -> {
            Bitmap photo = decodePhoto(resources, artwork, key, thumbnail);
            Landscape view = target.get();
            if (view == null) return;
            view.post(() -> {
                if (view.requestedPhotoKey != key) return;
                view.requestedPhotoKey = 0;
                view.failedPhotoKey = photo == null ? key : 0;
                view.photoCacheKey = key;
                view.photoBitmap = photo;
                view.invalidate();
            });
        });
    }

    private static Bitmap decodePhoto(android.content.res.Resources resources, int artwork, int key, boolean thumbnail) {
        Bitmap cached = FESTIVAL_PHOTOS.get(key);
        if (cached != null) return cached;
        var options = new BitmapFactory.Options();
        options.inSampleSize = thumbnail ? 2 : 1;
        Bitmap decoded = BitmapFactory.decodeResource(resources, artwork, options);
        if (decoded != null) FESTIVAL_PHOTOS.put(key, decoded);
        return decoded;
    }

    private float dpForPhoto(int dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private void drawBackdrop(Canvas canvas) {
        if (motion && getWidth() >= 160 && getHeight() >= 180) {
            if (backdrop == null) {
                int targetWidth = preserveAspect ? Math.round(360 * coverScale()) : getWidth();
                int targetHeight = preserveAspect ? Math.round(520 * coverScale()) : getHeight();
                var key = new SceneKey(style, daylight, preserveAspect, targetWidth, targetHeight);
                backdrop = BACKDROPS.get(key);
                if (backdrop == null) {
                    double scale = Math.min(1d, Math.sqrt(850_000d / ((double) targetWidth * targetHeight)));
                    int width = Math.max(1, (int) Math.round(targetWidth * scale));
                    int height = Math.max(1, (int) Math.round(targetHeight * scale));
                    backdrop = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                    Canvas bitmapCanvas = new Canvas(backdrop);
                    bitmapCanvas.scale(width / 360f, height / 520f);
                    drawScene(bitmapCanvas);
                    BACKDROPS.put(key, backdrop);
                }
            }
            canvas.drawBitmap(backdrop, null, artBounds, bitmapPaint);
        } else {
            if (scene == null) {
                var key = new SceneKey(style, daylight, preserveAspect, getWidth(), getHeight());
                scene = STATIC_SCENES.get(key);
                if (scene == null) {
                    scene = new Picture();
                    drawScene(scene.beginRecording(360, 520));
                    scene.endRecording();
                    STATIC_SCENES.put(key, scene);
                }
            }
            canvas.drawPicture(scene);
        }
    }

    private void drawScene(Canvas canvas) {
        if (WorldThemes.includes(style)) {
            WorldThemes.backdrop(canvas, paint, style, daylight);
            return;
        }
        if (style == LunarNewYear.SCENE) {
            LunarNewYear.backdrop(canvas, paint, daylight);
            return;
        }
        if (SeasonalThemes.hasArt(style)) {
            canvas.drawColor(daylight ? 0xffedf4e9 : 0xff121b17);
            return;
        }
        if (NewFestival.includes(style)) {
            FestivalScenes.backdrop(canvas, paint, style, daylight);
            return;
        }
        if (style == FestivalCalendar.BHOGI) {
            harvestDawn(canvas);
            return;
        }
        int[] sky = (daylight ? LIGHT_SKIES : SKIES)[style];
        paint.setShader(new LinearGradient(0, 0, 0, 520, sky, new float[]{0, .44f, .64f, 1}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, 360, 520, paint);
        paint.setShader(null);
        Random random = new Random(384 + style);
        for (int i = 0; i < 80; i++) {
            paint.setColor(Color.argb(36 + random.nextInt(130), 255, 221, 245));
            canvas.drawCircle(random.nextFloat() * 360, random.nextFloat() * 270, .4f + random.nextFloat() * 1.4f, paint);
        }
        canvas.save();
        canvas.translate(268, 126);
        canvas.scale(1, aspectCorrection());
        paint.setShader(new RadialGradient(0, 0, 43,
            new int[]{0xaaffdbb1, 0x00ffdbb1}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, 0, 43, paint);
        paint.setShader(null);
        paint.setColor(style == 5 ? 0xffffd27a : 0xffffeed9);
        canvas.drawCircle(0, 0, 18, paint);
        paint.setColor(0x29a37eaa);
        canvas.drawCircle(-5, -4, 4, paint);
        canvas.drawCircle(6, 5, 5, paint);
        canvas.restore();

        polygon(canvas, sky[1], 0, 334, 46, 302, 97, 318, 153, 270, 204, 318, 262, 282, 315, 319, 360, 298, 360, 394, 0, 394);
        if (style == 2) {
            mountFuji(canvas);
        } else {
            polygon(canvas, daylight ? sky[3] : 0xff4e3b6e, 2, 359, 61, 336, 108, 307, 190, 230, 213, 247, 243, 283, 295, 328, 360, 352, 360, 377, 0, 377);
            polygon(canvas, daylight ? 0xfff9eaf3 : 0xffc4a8d6, 149, 268, 190, 230, 213, 247, 231, 269, 212, 262, 207, 268, 197, 253, 192, 271, 180, 257, 171, 269, 170, 258);
            polygon(canvas, daylight ? 0x453b365d : 0x75302056, 190, 230, 194, 258, 184, 288, 172, 305, 206, 339, 99, 349, 140, 294);
        }
        polygon(canvas, sky[3], 0, 354, 48, 360, 77, 352, 129, 365, 204, 366, 251, 360, 279, 350, 321, 351, 360, 338, 360, 385, 0, 385);
        paint.setShader(new LinearGradient(0, 375, 0, 520, sky[1], sky[3], Shader.TileMode.CLAMP));
        canvas.drawRect(0, 375, 360, 520, paint);
        paint.setShader(null);
        for (int i = 0; i < 95; i++) {
            float y = 376 + random.nextFloat() * 144;
            float x = random.nextFloat() * 360;
            paint.setColor(i % 3 == 0 ? 0x65ff9cca : 0x65452d70);
            paint.setStrokeWidth(.5f + random.nextFloat() * 1.3f);
            canvas.drawLine(x, y, x + random.nextFloat() * 66, y, paint);
        }
        if (daylight) {
            // Reflected light follows the existing moon and spreads toward the near shore.
            for (int i = 0; i < 14; i++) {
                float depth = i / 13f;
                float y = 383 + depth * 127;
                float x = 268 + (float) Math.sin(i * 2.6f) * (3 + depth * 13);
                float halfWidth = 2 + depth * 17;
                paint.setColor(Color.argb(Math.round(100 - depth * 58), 255, 218, 177));
                paint.setStrokeWidth(.7f + depth * .65f);
                canvas.drawLine(x - halfWidth, y, x + halfWidth, y, paint);
            }
        }
        for (int i = 0; i < 19; i++) {
            int x = random.nextInt(360);
            float y = 375 - random.nextFloat() * 9;
            paint.setColor(0xffffbe79);
            canvas.drawRect(x, y, x + 2, y + 1.5f, paint);
        }
        if (style == 2) {
            canvas.save();
            scaleTree(canvas);
            blossoms(canvas, random);
            canvas.restore();
        }
        if (style == 3) {
            lamp(canvas, 72, 162, 1.15f);
            lamp(canvas, 321, 168, .7f);
            lamp(canvas, 198, 417, 1.4f);
        } else if (style == 4) {
            for (int i = 0; i < 5; i++) {
                float x = i < 3 ? 35 + i * 38 : 282 + (i - 3) * 43;
                christmasTree(canvas, x, 384 + i * 8, i % 2 == 0 ? .96f : .71f);
            }
        } else if (style == 5) {
            for (int i = 0; i < 4; i++) {
                float x = 54 + i * 76, y = 90 + (i % 2) * 72;
                paint.setColor(0xbfffffff);
                paint.setStrokeWidth(1);
                canvas.drawLine(x, y + 26, x - 24, y + 96, paint);
                polygon(canvas, i % 2 == 0 ? 0xfff6a14f : 0xffe9557f,
                    x, y - 23, x - 22, y, x, y + 26, x + 22, y);
                polygon(canvas, 0x60ffffff, x, y - 23, x, y + 26, x + 22, y);
            }
        } else if (style == FestivalCalendar.HALLOWEEN) {
            halloween(canvas);
        } else if (style == 7) {
            for (int i = 0; i < 9; i++) {
                float x = i * 44 - 9;
                polygon(canvas, i % 2 == 0 ? 0xffe28bb6 : 0xfffbc981, x, 75, x + 34, 82, x + 17, 105);
            }
        }
    }

    private void halloween(Canvas canvas) {
        pumpkin(canvas, 54, 424, 1.35f);
        pumpkin(canvas, 83, 444, .79f);
        pumpkin(canvas, 298, 407, 1.03f);
        pumpkin(canvas, 322, 430, .62f);
        for (int i = 0; i < 5; i++) {
            float x = 97 + i * 32, y = 149 + (i * 23) % 42;
            Path bat = new Path();
            bat.moveTo(x - 10, y - 4);
            bat.quadTo(x - 4, y - 6, x - 2, y + 1);
            bat.lineTo(x, y - 2);
            bat.lineTo(x + 2, y + 1);
            bat.quadTo(x + 5, y - 5, x + 11, y - 6);
            bat.quadTo(x + 6, y + 2, x + 2, y + 2);
            bat.lineTo(x, y + 5);
            bat.lineTo(x - 2, y + 2);
            bat.quadTo(x - 7, y + 2, x - 10, y - 4);
            paint.setColor(daylight ? 0xff754f79 : 0xff21182e);
            canvas.drawPath(bat, paint);
        }
    }

    private void pumpkin(Canvas canvas, float x, float y, float size) {
        canvas.save();
        canvas.translate(x, y);
        scaleTree(canvas);
        canvas.scale(size, size);
        glow(canvas, 0, 0, 28, daylight ? 0x78ffb450 : 0xaaff9637);
        paint.setColor(0xffd86f38);
        canvas.drawOval(-17, -11, 17, 12, paint);
        paint.setColor(0xffec8e43);
        canvas.drawOval(-10, -12, 10, 12, paint);
        paint.setColor(0xff6b7344);
        canvas.drawRoundRect(-2.5f, -17, 2.5f, -10, 2, 2, paint);
        polygon(canvas, 0xffffd678, -10, 1, -5, -6, -2, 1);
        polygon(canvas, 0xffffd678, 2, 1, 6, -6, 10, 1);
        polygon(canvas, 0xff6f2946, -9, 4, -2, 6, 3, 4, 9, 3, 4, 9, -4, 9);
        canvas.restore();
    }

    private void mountFuji(Canvas canvas) {
        Path silhouette = new Path();
        silhouette.moveTo(-12, 363);
        silhouette.cubicTo(77, 350, 102, 315, 151, 249);
        silhouette.quadTo(168, 227, 174, 219);
        silhouette.quadTo(184, 222, 201, 219);
        silhouette.cubicTo(224, 249, 253, 320, 372, 365);
        silhouette.close();
        paint.setShader(new LinearGradient(0, 220, 0, 365,
            daylight ? 0xff787ca9 : 0xff7775ac, daylight ? 0xff4a5783 : 0xff3a3c76, Shader.TileMode.CLAMP));
        canvas.drawPath(silhouette, paint);
        paint.setShader(null);
        polygon(canvas, daylight ? 0xfffff6fa : 0xffeee3ff,
            149, 252, 174, 219, 184, 222, 201, 219, 225, 259, 209, 252,
            201, 263, 191, 249, 181, 259, 171, 249, 158, 260, 160, 251);
        polygon(canvas, 0x49414171, 201, 220, 225, 259, 254, 302, 285, 328, 329, 352,
            259, 347, 226, 315, 213, 267, 201, 252);
        polygon(canvas, 0x30e0defa, 174, 243, 186, 254, 185, 297, 155, 330, 130, 344, 157, 297);
    }

    private void harvestDawn(Canvas canvas) {
        int[] colors = daylight
            ? new int[]{0xffffe2cf, 0xffffac7d, 0xffffdf98, 0xff647451}
            : new int[]{0xff28284e, 0xff96546a, 0xffffad6a, 0xff373f39};
        paint.setShader(new LinearGradient(0, 0, 0, 520, colors,
            new float[]{0, .41f, .61f, 1}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, 360, 520, paint);
        paint.setShader(null);
        canvas.save();
        canvas.translate(256, 277);
        scaleTree(canvas);
        glow(canvas, 0, 0, 58, 0xffffb968);
        paint.setColor(0xffffdf9b);
        canvas.drawCircle(0, 0, 22, paint);
        canvas.restore();
        polygon(canvas, daylight ? 0xffac8b85 : 0xff775578,
            0, 310, 42, 297, 104, 304, 146, 287, 190, 307, 244, 300, 295, 287, 360, 300, 360, 377, 0, 377);
        polygon(canvas, daylight ? 0xff797b66 : 0xff494d50,
            0, 343, 66, 319, 123, 328, 190, 318, 244, 337, 314, 316, 360, 328, 360, 443, 0, 443);
        for (int i = 0; i < 4; i++) {
            float x = 24 + i * 28, y = 329 - (i % 2) * 6;
            polygon(canvas, 0xff554859, x, y, x + 18, y, x + 18, y + 19, x, y + 19);
            polygon(canvas, 0xff694354, x - 4, y + 1, x + 8, y - 10, x + 23, y + 1);
            paint.setColor(0xffffc279);
            canvas.drawRect(x + 5, y + 7, x + 9, y + 12, paint);
        }
        int[] fields = daylight ? new int[]{0xff98a36f, 0xff818c5c, 0xff6d7951, 0xff5e6549}
            : new int[]{0xff657451, 0xff596649, 0xff495742, 0xff3b493c};
        for (int i = 0; i < fields.length; i++) {
            float y = 346 + i * 37;
            Path field = new Path();
            field.moveTo(0, y + 20);
            field.cubicTo(110, y - 20, 247, y + 49, 360, y + 5);
            field.lineTo(360, 520);
            field.lineTo(0, 520);
            field.close();
            paint.setColor(fields[i]);
            canvas.drawPath(field, paint);
        }
        paint.setColor(0x33ffe1a4);
        paint.setStrokeWidth(1.5f);
        for (int i = 0; i < 19; i++) {
            float x = (i * 49) % 360;
            float y = 374 + (i * 29) % 125;
            canvas.drawLine(x, y, x + 11, y - 3, paint);
        }
        canvas.save();
        canvas.translate(119, 462);
        scaleTree(canvas);
        canvas.scale(2.0f, 2.0f);
        BhogiFire.drawFlame(canvas, paint, 0);
        canvas.restore();
    }

    private void scaleTree(Canvas canvas) {
        float horizontal = getWidth() / 360f;
        float vertical = getHeight() / 520f;
        float scale = Math.min(horizontal, vertical);
        canvas.scale(scale / horizontal, scale / vertical);
    }

    private void christmasTree(Canvas canvas, float x, float y, float size) {
        canvas.save();
        canvas.translate(x, y);
        scaleTree(canvas);
        canvas.scale(size, size);
        paint.setColor(0xff73514c);
        canvas.drawRect(-3, -8, 3, 7, paint);
        for (int tier = 0; tier < 4; tier++) {
            float base = -49 + 16 * tier;
            float half = 12 + tier * 7;
            polygon(canvas, daylight ? 0xff41796d : 0xff16483f, 0, base - 31, -half, base, half, base);
            polygon(canvas, daylight ? 0xffe9fbff : 0xffbbdee8,
                0, base - 30, -half * .57f, base - 12, -half * .17f, base - 16,
                half * .15f, base - 10, half * .55f, base - 12);
            for (int bulb = 0; bulb < 3; bulb++) {
                glow(canvas, (bulb - 1) * half * .7f, base - 8 + (bulb % 2) * 5, 7 + tier,
                    bulb == 1 && tier % 2 == 0 ? 0xffffa5b5 : 0xffffcf77);
            }
        }
        glow(canvas, 0, -80, 14, 0xffffd77a);
        polygon(canvas, 0xffffe6a3, 0, -86, 2, -82, 6, -80, 2, -78, 0, -74, -2, -78, -6, -80, -2, -82);
        canvas.restore();
    }

    private void glow(Canvas canvas, float x, float y, float radius, int color) {
        paint.setShader(new RadialGradient(x, y, radius,
            new int[]{color, color & 0xffffff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, radius, paint);
        paint.setShader(null);
        paint.setColor(color);
        canvas.drawCircle(x, y, 1.4f, paint);
    }

    void pulse(float x, float y) {
        if (!motion || getWidth() == 0 || getHeight() == 0) return;
        if (preserveAspect) {
            float scale = coverScale();
            rippleX = (x - (getWidth() - 360 * scale) / 2) / scale;
            rippleY = (y - (getHeight() - 520 * scale) * .45f) / scale;
        } else {
            rippleX = x * 360 / getWidth();
            rippleY = y * 520 / getHeight();
        }
        touched = SystemClock.uptimeMillis();
        invalidate();
    }

    private void lamp(Canvas canvas, float x, float y, float size) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(size, size);
        paint.setShader(new RadialGradient(0, -14, 58,
            new int[]{0xafffc16a, 0x00ffc16a}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -14, 58, paint);
        paint.setShader(null);
        paint.setColor(0xffb45238);
        canvas.drawOval(-27, -2, 27, 17, paint);
        paint.setColor(0xffffc35a);
        canvas.drawOval(-27, -5, 27, 5, paint);
        Path flame = new Path();
        flame.moveTo(1, -37);
        flame.cubicTo(7, -22, 17, -10, 2, -3);
        flame.cubicTo(-14, -4, -12, -15, 1, -37);
        flame.close();
        paint.setColor(0xffffaa49);
        canvas.drawPath(flame, paint);
        paint.setColor(0xfffff1a6);
        canvas.drawOval(-4, -18, 5, -4, paint);
        canvas.restore();
    }

    private void particles(Canvas canvas, float seconds) {
        if (style == FestivalCalendar.DIWALI) {
            drawDiwaliEmbers(canvas, seconds);
            return;
        }
        for (int i = 0; i < 22; i++) {
            float progress = (seconds * (.058f + i % 5 * .009f) + i * .173f) % 1;
            float x = (i * 83 % 340) + (float) Math.sin(i + seconds * .85f) * 18;
            float y = 45 + progress * 475;
            if (style == 2) x = 32 + i * 43 % 189 + progress * 110 + (float) Math.sin(i + seconds) * 18;
            if (style == LunarNewYear.SCENE) y = 475 - progress * 420;
            if (style == 3 || style == FestivalCalendar.HALLOWEEN) y = 475 - progress * 420;
            if (style == FestivalCalendar.BHOGI) {
                x = 113 + (i % 7) * 2 + (float) Math.sin(seconds + i) * (2 + 29 * progress);
                y = 448 - progress * 232;
            }
            int alpha = (int) (215 * Math.min(1f, Math.min(progress * 9f, (1f - progress) * 9f)));
            int tint = style == 2 ? (daylight ? 0xb94f86 : 0xffb5da) :
                (style == 3 || style == 6 || style == LunarNewYear.SCENE) ? 0xffd074 :
                daylight ? 0x6685a3 : 0xe9f7ff;
            paint.setColor((alpha << 24) | tint);
            if (style == 2 || style == 5) {
                canvas.save();
                canvas.rotate(i * 19 + seconds * 30, x, y);
                canvas.drawOval(x - 3, y - 6, x + 3, y + 6, paint);
                canvas.restore();
            } else {
                canvas.drawCircle(x, y, 1.2f + i % 3, paint);
            }
        }
    }

    private void drawDiwaliEmbers(Canvas canvas, float seconds) {
        java.util.Arrays.fill(diwaliCounts, 0);
        for (int i = 0; i < 22; i++) {
            float progress = (seconds * (.058f + i % 5 * .009f) + i * .173f) % 1;
            float brightness = Math.min(1f, Math.min(progress * 9f, (1f - progress) * 9f));
            int bucket = Math.min(3, (int) (brightness * 4));
            int position = diwaliCounts[bucket];
            diwaliEmbers[bucket][position] = i * 83 % 340 + (float) Math.sin(i + seconds * .85f) * 18;
            diwaliEmbers[bucket][position + 1] = 475 - progress * 420;
            diwaliCounts[bucket] += 2;
        }
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int bucket = 0; bucket < diwaliEmbers.length; bucket++) {
            paint.setStrokeWidth(2.5f + 1.2f * bucket);
            paint.setColor(((28 + 59 * bucket) << 24) | 0xffd074);
            canvas.drawPoints(diwaliEmbers[bucket], 0, diwaliCounts[bucket], paint);
        }
    }

    private void blossoms(Canvas canvas, Random random) {
        paint.setColor(0xff361b34);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(10);
        canvas.drawLine(-10, 128, 149, 50, paint);
        paint.setStrokeWidth(5);
        canvas.drawLine(57, 97, 245, 78, paint);
        canvas.drawLine(74, 88, 118, -5, paint);
        canvas.drawLine(148, 50, 213, -5, paint);
        canvas.drawLine(165, 86, 221, 123, paint);
        canvas.drawLine(19, 109, 63, 143, paint);
        for (int i = 0; i < 65; i++) {
            float x = random.nextFloat() * 252;
            float y = 109 - x * .27f + (random.nextFloat() - .5f) * 73;
            if (i % 4 == 0) y *= .31f;
            float size = 2.1f + random.nextFloat() * 3f;
            paint.setColor(i % 3 == 0 ? 0xffc15797 : i % 2 == 0 ? 0xffe88eb7 : 0xffffbacf);
            for (int petal = 0; petal < 5; petal++) {
                double angle = petal * Math.PI * .4;
                canvas.drawCircle(x + (float) Math.cos(angle) * size, y + (float) Math.sin(angle) * size, size, paint);
            }
            paint.setColor(0xfff8d7ae);
            canvas.drawCircle(x, y, size * .45f, paint);
        }
    }

    private void polygon(Canvas canvas, int color, float... points) {
        Path path = new Path();
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
        path.close();
        paint.setColor(color);
        canvas.drawPath(path, paint);
    }
}
