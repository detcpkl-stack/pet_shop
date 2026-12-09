package com.pawfect.petshop.java;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.pawfect.petshop.java.data.PetShopRepository;
import com.pawfect.petshop.java.model.CartItem;
import com.pawfect.petshop.java.model.Product;
import com.pawfect.petshop.java.ui.ProductAdapter;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnProductActionListener {

    private final List<Product> allProducts = new ArrayList<>();
    private final List<CartItem> cart = new ArrayList<>();
    private String selectedCategory = "All";
    private String searchQuery = "";
    private boolean inStockOnly = false;

    private MaterialToolbar toolbar;
    private ProductAdapter adapter;
    private ExtendedFloatingActionButton fabCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        allProducts.addAll(PetShopRepository.createInitialProducts());

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        TextInputEditText etSearch = findViewById(R.id.etSearch);
        Chip chipInStock = findViewById(R.id.chipInStock);
        ChipGroup chipGroup = findViewById(R.id.chipGroupCategories);
        RecyclerView rvProducts = findViewById(R.id.rvProducts);
        fabCart = findViewById(R.id.fabCart);

        for (String category : PetShopRepository.CATEGORIES) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            if ("All".equals(category)) {
                chip.setChecked(true);
            }
            chip.setOnClickListener(v -> {
                selectedCategory = category;
                refreshProducts();
            });
            chipGroup.addView(chip);
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim().toLowerCase(Locale.US) : "";
                refreshProducts();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipInStock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            inStockOnly = isChecked;
            refreshProducts();
        });

        adapter = new ProductAdapter(this);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        rvProducts.setAdapter(adapter);

        fabCart.setOnClickListener(v -> showCartDialog());

        refreshProducts();
        updateHeaderAndCart();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Export Stock (.csv / Excel)")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            exportInventoryToCsv();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void refreshProducts() {
        List<Product> filtered = new ArrayList<>();
        for (Product p : allProducts) {
            boolean catOk = "All".equals(selectedCategory) || p.getCategory().equalsIgnoreCase(selectedCategory);
            boolean stockOk = !inStockOnly || p.getStock() > 0;
            boolean searchOk = searchQuery.isEmpty()
                    || p.getName().toLowerCase(Locale.US).contains(searchQuery)
                    || p.getBrand().toLowerCase(Locale.US).contains(searchQuery)
                    || p.getSku().toLowerCase(Locale.US).contains(searchQuery);
            if (catOk && stockOk && searchOk) {
                filtered.add(p);
            }
        }
        adapter.submitList(filtered);
        updateHeaderAndCart();
    }

    private void updateHeaderAndCart() {
        int totalUnits = 0;
        for (Product p : allProducts) {
            totalUnits += p.getStock();
        }
        toolbar.setSubtitle(totalUnits + " total units in stock");

        int cartCount = 0;
        for (CartItem item : cart) {
            cartCount += item.getQuantity();
        }
        fabCart.setText("Cart (" + cartCount + ")");
    }

    @Override
    public void onProductClick(Product p) {
        String details = p.getEmoji() + "  " + p.getBrand() + " • SKU: " + p.getSku() + "\n"
                + "Category: " + p.getCategory() + " • Size: " + p.getWeightOrSize() + "\n"
                + "Price: " + String.format(Locale.US, "$%.2f", p.getPrice()) + " • Stock: " + p.getStock() + "\n\n"
                + p.getDescription();

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(p.getName())
                .setMessage(details)
                .setNegativeButton("Close", null);

        if (p.getStock() > 0) {
            builder.setPositiveButton("Add 1 to Cart", (dialog, which) -> addToCart(p));
        }
        builder.show();
    }

    @Override
    public void onAddClick(Product p) {
        addToCart(p);
    }

    private void addToCart(Product product) {
        if (product.getStock() <= 0) {
            Toast.makeText(this, "Out of stock", Toast.LENGTH_SHORT).show();
            return;
        }
        for (CartItem item : cart) {
            if (item.getProduct().getId().equals(product.getId())) {
                if (item.getQuantity() < product.getStock()) {
                    item.setQuantity(item.getQuantity() + 1);
                    updateHeaderAndCart();
                    Toast.makeText(this, "Added to cart (" + item.getQuantity() + ")", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Max available stock reached", Toast.LENGTH_SHORT).show();
                }
                return;
            }
        }
        cart.add(new CartItem(product, 1));
        updateHeaderAndCart();
        Toast.makeText(this, "Added " + product.getName() + " to cart", Toast.LENGTH_SHORT).show();
    }

    private void showCartDialog() {
        if (cart.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Shopping Cart")
                    .setMessage("Your cart is empty.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        double subtotal = 0.0;
        for (CartItem item : cart) {
            double line = item.getLineTotal();
            subtotal += line;
            sb.append("• ").append(item.getProduct().getName())
                    .append(" x").append(item.getQuantity())
                    .append(" — ").append(String.format(Locale.US, "$%.2f", line))
                    .append("\n");
        }
        double tax = subtotal * 0.08;
        double total = subtotal + tax;
        sb.append("\nSubtotal: ").append(String.format(Locale.US, "$%.2f", subtotal));
        sb.append("\nTax (8%): ").append(String.format(Locale.US, "$%.2f", tax));
        sb.append("\nTotal: ").append(String.format(Locale.US, "$%.2f", total));

        new AlertDialog.Builder(this)
                .setTitle("Checkout Summary")
                .setMessage(sb.toString())
                .setNegativeButton("Clear Cart", (d, w) -> {
                    cart.clear();
                    updateHeaderAndCart();
                })
                .setNeutralButton("Close", null)
                .setPositiveButton("Complete Checkout", (d, w) -> completeCheckout(total))
                .show();
    }

    private void completeCheckout(double total) {
        for (CartItem item : cart) {
            Product p = item.getProduct();
            p.setStock(p.getStock() - item.getQuantity());
        }
        cart.clear();
        refreshProducts();
        Toast.makeText(
                this,
                "Order placed (" + String.format(Locale.US, "$%.2f", total) + ")! Stock updated.",
                Toast.LENGTH_LONG
        ).show();
    }

    private void exportInventoryToCsv() {
        try {
            File exportsDir = new File(getCacheDir(), "exports");
            if (!exportsDir.exists() && !exportsDir.mkdirs()) {
                Toast.makeText(this, "Could not create export folder", Toast.LENGTH_SHORT).show();
                return;
            }
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date());
            File csvFile = new File(exportsDir, "Pawfect_PetShop_Stock_" + stamp + ".csv");

            StringBuilder csv = new StringBuilder();
            csv.append("SKU,Product Name,Category,Brand,Size/Weight,Unit Price ($),Stock Qty,Reorder Level,Stock Status,Inventory Value ($)\n");

            int totalUnits = 0;
            double totalValue = 0.0;
            for (Product p : allProducts) {
                double val = p.getPrice() * p.getStock();
                totalUnits += p.getStock();
                totalValue += val;
                String safeName = "\"" + p.getName().replace("\"", "\"\"") + "\"";
                String safeBrand = "\"" + p.getBrand().replace("\"", "\"\"") + "\"";
                csv.append(p.getSku()).append(",")
                        .append(safeName).append(",")
                        .append(p.getCategory()).append(",")
                        .append(safeBrand).append(",")
                        .append(p.getWeightOrSize()).append(",")
                        .append(String.format(Locale.US, "%.2f", p.getPrice())).append(",")
                        .append(p.getStock()).append(",")
                        .append(p.getReorderLevel()).append(",")
                        .append(p.getStockStatus()).append(",")
                        .append(String.format(Locale.US, "%.2f", val)).append("\n");
            }
            csv.append(",,,,,TOTAL,").append(totalUnits).append(",,,")
                    .append(String.format(Locale.US, "%.2f", totalValue)).append("\n");

            try (FileOutputStream fos = new FileOutputStream(csvFile)) {
                fos.write(csv.toString().getBytes(StandardCharsets.UTF_8));
            }

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", csvFile);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_SUBJECT, "Pawfect Pet Shop Inventory Report");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share Stock CSV to Excel / Drive"));
        } catch (Exception e) {
            Toast.makeText(this, "Export error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
