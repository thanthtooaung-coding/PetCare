package com.elysha.petcare.ui.onboarding;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;

class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.Holder> {
    private final OnboardingPage[] pages = OnboardingPage.all();

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding_page, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        OnboardingPage p = pages[position];
        h.image.setImageDrawable(roundedIllustration(h.image.getResources(), p.image));
        h.image.setContentDescription(h.image.getContext().getString(p.imageDescription));
        h.title.setText(p.title);
        h.text.setText(p.text);
    }

    /** Decodes the packaged illustration at its native size and softens its corners (the circle art is unaffected). */
    static RoundedBitmapDrawable roundedIllustration(Resources res, int drawableId) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false; // nodpi asset: keep its pixels, the ImageView scales it with fitCenter
        Bitmap bmp = BitmapFactory.decodeResource(res, drawableId, o);
        RoundedBitmapDrawable d = RoundedBitmapDrawableFactory.create(res, bmp);
        d.setCornerRadius(bmp.getWidth() * 0.09f);
        d.setAntiAlias(true);
        return d;
    }

    @Override public int getItemCount() { return pages.length; }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView title;
        final TextView text;

        Holder(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.image);
            title = v.findViewById(R.id.title);
            text = v.findViewById(R.id.text);
        }
    }
}
