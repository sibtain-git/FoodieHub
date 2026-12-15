package com.example.foodiehub;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private LinearLayout menuContainer;
    private TextView cartBadge, orderSummary;
    private EditText searchBox;
    private int cartCount = 0;
    private double total = 0;
    private final ArrayList<Food> foods = new ArrayList<>();

    static class Food {
        String name, description;
        double price;
        int image;
        Food(String n, String d, double p, int i) {
            name = n; description = d; price = p; image = i;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        menuContainer = findViewById(R.id.menuContainer);
        cartBadge = findViewById(R.id.cartBadge);
        orderSummary = findViewById(R.id.orderSummary);
        searchBox = findViewById(R.id.searchBox);

        foods.add(new Food("Classic Burger", "Juicy patty, cheese & fresh lettuce", 650, R.drawable.food_burger));
        foods.add(new Food("Cheesy Pizza", "Oven-baked pizza with extra cheese", 950, R.drawable.food_pizza));
        foods.add(new Food("Fresh Cool Drink", "Chilled and refreshing summer drink", 220, R.drawable.food_drink));
        foods.add(new Food("Double Burger", "Double patty with our special sauce", 850, R.drawable.food_burger));
        foods.add(new Food("Pizza Slice", "A delicious slice for your cravings", 350, R.drawable.food_pizza));

        renderMenu("");

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderMenu(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        Button checkout = findViewById(R.id.checkoutButton);
        checkout.setOnClickListener(v -> {
            if (cartCount == 0) {
                Toast.makeText(this, "Your cart is empty. Add a food item first!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, String.format(Locale.getDefault(),
                        "Order placed! Total: Rs. %.0f. Thank you!", total), Toast.LENGTH_LONG).show();
                cartCount = 0;
                total = 0;
                updateCart();
            }
        });

        findViewById(R.id.rootScroll).startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
    }

    private void renderMenu(String query) {
        menuContainer.removeAllViews();
        for (Food food : foods) {
            if (!food.name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            card.setBackground(getDrawable(R.drawable.card_bg));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(112));
            cardParams.bottomMargin = dp(10);
            menuContainer.addView(card, cardParams);

            ImageView image = new ImageView(this);
            image.setImageResource(food.image);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(image, new LinearLayout.LayoutParams(dp(82), dp(82)));

            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setPadding(dp(12), 0, dp(4), 0);
            LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            card.addView(details, detailParams);

            TextView name = new TextView(this);
            name.setText(food.name);
            name.setTextColor(Color.rgb(41, 35, 33));
            name.setTextSize(16);
            name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            details.addView(name);

            TextView desc = new TextView(this);
            desc.setText(food.description);
            desc.setTextColor(Color.rgb(140, 129, 122));
            desc.setTextSize(11);
            details.addView(desc);

            TextView price = new TextView(this);
            price.setText(String.format(Locale.getDefault(), "Rs. %.0f", food.price));
            price.setTextColor(Color.rgb(240, 100, 50));
            price.setTextSize(14);
            price.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            LinearLayout.LayoutParams priceParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            priceParams.topMargin = dp(5);
            details.addView(price, priceParams);

            Button add = new Button(this);
            add.setText("+ Add");
            add.setTextAllCaps(false);
            add.setTextColor(Color.WHITE);
            add.setTextSize(12);
            add.setPadding(dp(5), 0, dp(5), 0);
            add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(240, 100, 50)));
            card.addView(add, new LinearLayout.LayoutParams(dp(72), dp(42)));
            add.setOnClickListener(v -> {
                cartCount++;
                total += food.price;
                updateCart();
                card.animate().scaleX(1.025f).scaleY(1.025f).setDuration(120)
                        .withEndAction(() -> card.animate().scaleX(1f).scaleY(1f).setDuration(120));
                Toast.makeText(this, food.name + " added to cart", Toast.LENGTH_SHORT).show();
            });
            card.setAlpha(0f);
            card.animate().alpha(1f).setDuration(350).start();
        }
    }

    private void updateCart() {
        cartBadge.setText("🛒\n" + cartCount);
        orderSummary.setText(cartCount == 0
                ? "Your cart is empty. Add something delicious!"
                : "Items in cart: " + cartCount + "\nTotal amount: Rs. " + String.format(Locale.getDefault(), "%.0f", total));
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
