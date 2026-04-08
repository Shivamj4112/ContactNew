package plugin.adsdk.service;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import plugin.adsdk.R;

@SuppressWarnings("unused")
public abstract class NativeFirstAdsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final BaseActivity context;
    private final String adID;

    @AdsUtility.NativeSize
    private final int size;
    public static final int AD = 1;

    public NativeFirstAdsAdapter(BaseActivity context, String adID, @AdsUtility.NativeSize int size) {
        this.context = context;
        this.adID = adID;
        this.size = size;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        if (viewType == AD) {
            AdRecyclerHolder holder;
            holder = new AdRecyclerHolder(LayoutInflater.from(viewGroup.getContext())
                    .inflate(R.layout.ad_item_native_container, viewGroup, false));
            if (size == AdsUtility.NativeSize.EXTRA_SMALL)
                context.nativeAdapterAd(holder.ad_container, adID, R.layout.ad_native_extra_small, (int) context.getResources().getDimension(R.dimen.small_native_ad_height), holder.ad_container, AdsUtility.config.mainScreenNativeButtonColor);
            else if (size == AdsUtility.NativeSize.SMALL)
                context.nativeAdapterAd(holder.ad_container, adID, R.layout.ad_native_small, (int) context.getResources().getDimension(R.dimen.small_native_ad_height_language), holder.ad_container, AdsUtility.config.mainScreenNativeButtonColor);
            else if (size == AdsUtility.NativeSize.MEDIUM)
                context.nativeAdapterAd(holder.ad_container, adID, R.layout.ad_native_medium, (int) context.getResources().getDimension(R.dimen.medium_native_ad_height), holder.ad_container, AdsUtility.config.mainScreenNativeButtonColor);
            else if (size == AdsUtility.NativeSize.LARGE)
                context.nativeAdapterAd(holder.ad_container, adID, R.layout.ad_native_big, (int) context.getResources().getDimension(R.dimen.moderate_native_ad_height), holder.ad_container, AdsUtility.config.mainScreenNativeButtonColor);
            else if (size == AdsUtility.NativeSize.EXTRA_LARGE)
                context.nativeAdapterAd(holder.ad_container, adID, R.layout.ad_native_big, (int) context.getResources().getDimension(R.dimen.native_ad_height), holder.ad_container, AdsUtility.config.mainScreenNativeButtonColor);
            else
                context.nativeAdapterAd(holder.ad_container, adID, R.layout.ad_native_big, (int) context.getResources().getDimension(R.dimen.moderate_native_ad_height), holder.ad_container, AdsUtility.config.mainScreenNativeButtonColor);
            return holder;
        }
        return createView(viewGroup, viewType);
    }

    static class AdRecyclerHolder extends RecyclerView.ViewHolder {
        public FrameLayout ad_container;

        AdRecyclerHolder(View view) {
            super(view);
            this.ad_container = view.findViewById(R.id.ad_container);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder baseHolder, int position) {
        if (getItemViewType(baseHolder.getAdapterPosition()) != AD) {
            bindView(baseHolder, getRealPosition(baseHolder.getAdapterPosition()));
        }
    }

    public abstract void bindView(@NonNull RecyclerView.ViewHolder baseHolder, int position);

    public abstract RecyclerView.ViewHolder createView(@NonNull ViewGroup viewGroup, int viewType);

    public int viewType() {
        return 0;
    }

    public abstract int itemCount();

    private int getRealPosition(int position) {
        if (itemCount() <= 6) {
            return position;
        }
        int additionalContent = 1; //first position native
        return position - additionalContent;
    }

    @Override
    public int getItemCount() {
        if (itemCount() <= 6) {
            return itemCount();
        }
        int additionalContent = itemCount() > 0 ? 1 : 0; //first position native
        return itemCount() + additionalContent;
    }

    @Override
    public int getItemViewType(int position) {
        if (itemCount() <= 6) {
            return viewType();
        }
        if (position == 0) return AD;
        return viewType();
    }
}
