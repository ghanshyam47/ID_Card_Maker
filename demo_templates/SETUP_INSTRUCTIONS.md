# Demo Templates Setup

These are ready-to-use ID card templates you can load into the application immediately.

## Files included

1. **modern_portrait_card.fxml** — Vertical/portrait style card with modern blue gradient
2. **modern_landscape_card.fxml** — Horizontal/landscape style card with sidebar photo

## How to use

### Step 1: Copy the template files

Both FXML files are in this folder:

`e:\IDCardMaker\demo_templates\`

You can keep them here or move them anywhere on your system.

### Step 2: Launch the app

Run the app with your demo license key:

`IDCMK-BULKI-DCARD-2026X-BZ`

### Step 3: Load the template

In the dashboard, click:

⚙️ **Load Template**

Then select either:

- `modern_portrait_card.fxml` (for vertical cards)
- `modern_landscape_card.fxml` (for horizontal cards)

### Step 4: Export the empty template

Click: **Export Excel Template**

This creates a `.xlsx` file with column headers matching the template fields:

- `lblName` → Employee name
- `lblIdNumber` → Employee ID
- `lblRole` → Job title/position
- `lblDepartment` → Department name
- `idPhoto` → Employee photo filename

### Step 5: Prepare your data

Edit the Excel file and add your employee records. Use one row per employee.

For the `idPhoto` column, enter just the filename (e.g., `12345678.jpg`).

### Step 6: Set up photos folder

Create a folder with employee photos. Name each photo file to match the ID:

```
photos/
├── 10001.jpg
├── 10002.jpg
├── 10003.png
└── ...
```

### Step 7: Generate cards

In the app:

1. **Import Excel** → select your data file
2. **Choose Photo Folder** → select the folder with photos
3. **Choose Output Folder** → where to save PNG and PDF files
4. **Generate Batch** → click to start rendering

## Field reference

The templates use these exact field names (fx:id):

| Field           | Purpose                              |
| --------------- | ------------------------------------ |
| `lblName`       | Employee full name                   |
| `lblIdNumber`   | Unique employee ID or number         |
| `lblRole`       | Job title or position                |
| `lblDepartment` | Department or team name              |
| `idPhoto`       | Employee photograph (ImageView node) |

## Customization

You can edit these FXML files in **Scene Builder**:

1. Open Scene Builder
2. File → Open → select `.fxml` file
3. Edit layout, colors, text, sizing
4. File → Save
5. Load again in the app

## Tips

- Keep the `fx:id` names exactly as they are
- Make sure each ID in your Excel matches a photo filename
- Supported photo formats: `.jpg`, `.jpeg`, `.png`, `.bmp`
- Cards are rendered at 3x scale for print-ready quality (300 DPI equivalent)

## Example data

Sample Excel structure:

| lblName              | lblIdNumber | lblRole         | lblDepartment | idPhoto   |
| -------------------- | ----------- | --------------- | ------------- | --------- |
| John Alexander Doe   | 10001       | Senior Engineer | Engineering   | 10001.jpg |
| Jane Elizabeth Smith | 10002       | Product Manager | Product       | 10002.jpg |
| Michael Chen         | 10003       | Designer        | Design        | 10003.png |

That's it! Your batch will render as:

- PNG files: `10001.png`, `10002.png`, `10003.png`
- PDF file: `bulk-id-cards.pdf` (all cards stitched together)
