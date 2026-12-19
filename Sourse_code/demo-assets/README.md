# Geberehub Temporary Demo Images

This folder contains organized temporary placeholder images used to populate the demo accounts and products.

## Folder Structure

- `profiles/`
  - `farmer_abebe.png` — Abebe Dinku (Farmer 1)
  - `farmer_tigist.jpg` — Tigist Bekele (Farmer 2)
  - `farmer_samuel.png` — Samuel Girma (Farmer 3)
  - `buyer_addis_table.png` — Addis Table Bistro (Buyer 1 logo)
  - `buyer_green_basket.jpg` — Green Basket Market (Buyer 2 logo)
  - `buyer_hana.png` — Hana Mulugeta (Buyer 3 avatar)
- `farms/`
  - `farm_rift_valley.jpg` — Rift Valley Fresh Farm
  - `farm_menagesha_highland.png` — Menagesha Highland Harvest
  - `farm_awash_orchard.jpg` — Awash Sun Orchard & Dairy
- `products/`
  - `<product_slug>_1.jpg` & `<product_slug>_2.png` — Primary and secondary gallery photos for each of the 12 demo products.

## How to Replace With Your Final Pictures

1. **Recommended (Through the Web UI)**:
   - Sign in as the Farmer or Buyer, open **Profile** (or **My Products -> Edit**), choose your new JPEG, PNG, or WebP image (max 5 MB), preview it, and save. Old uploaded files are automatically cleaned up.
2. **Direct Replacement on Disk**:
   - Uploaded files served by `/uploads/*` are stored in `C:\Users\KALEAB\Documents\NetBeansProjects\Geberehub\uploads\` inside `profiles\`, `farms\`, and `products\`.
   - You may also replace the files in `uploads\` directly using the exact filenames recorded in SQLite (`users.profile_image`, `farmers.farm_image`, `products.product_image`, `product_images.image_path`), keeping JPEG/PNG/WebP format.
