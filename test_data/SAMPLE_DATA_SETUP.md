# Test Data Setup Guide

This folder contains everything you need to test the ID Card Maker application end-to-end.

## What's included

1. **sample_employees.csv** — Employee data in CSV format
2. **photos/** — Sample photo directory (needs images)
3. **output/** — Empty folder for batch generation results
4. **EXCEL_IMPORT.md** — Instructions to create Excel file
5. This file

## Quick Start (5 minutes)

### Step 1: Prepare the Excel file

You have two options:

**Option A: Use the CSV file (fastest)**

- Open `sample_employees.csv` in Excel
- Save as `.xlsx` format (Excel Workbook)
- Save as `employee_data.xlsx` in this folder

**Option B: Create manually in Excel**

- Open Excel
- Create columns: `lblName`, `lblIdNumber`, `lblRole`, `lblDepartment`, `idPhoto`
- Add 5-10 employee rows (see sample data below)
- Save as `employee_data.xlsx`

### Step 2: Get sample photos

Download or create 10 photo files and save them in the `photos/` folder with names matching the ID:

```
photos/
├── 10001.jpg      (for John Alexander Doe)
├── 10002.jpg      (for Jane Elizabeth Smith)
├── 10003.jpg      (for Michael Chen)
├── 10004.jpg      (for Sarah Johnson)
├── 10005.jpg      (for Robert Williams)
├── 10006.jpg      (for Emily Rodriguez)
├── 10007.jpg      (for David Kumar)
├── 10008.jpg      (for Lisa Thompson)
├── 10009.jpg      (for Christopher Lee)
└── 10010.jpg      (for Jessica Martinez)
```

**No photos available?** For testing WITHOUT photos:

- Just leave the `photos/` folder empty
- The app will render cards with blank photo areas
- This still tests the batch generation pipeline

### Step 3: Load template in app

1. Launch the app with license: `IDCMK-BULKI-DCARD-2026X-BZ`
2. Click **Load Template** → select `e:\IDCardMaker\demo_templates\modern_portrait_card.fxml`
3. Click **Import Excel** → select `employee_data.xlsx` from this folder
4. Click **Choose Photo Folder** → select `photos/` subfolder here
5. Click **Choose Output Folder** → select `output/` subfolder here
6. Click **Generate Batch**

## Sample Employee Data

| lblName              | lblIdNumber | lblRole                  | lblDepartment   | idPhoto |
| -------------------- | ----------- | ------------------------ | --------------- | ------- |
| John Alexander Doe   | 10001       | Senior Software Engineer | Engineering     | 10001   |
| Jane Elizabeth Smith | 10002       | Product Manager          | Product         | 10002   |
| Michael Chen         | 10003       | UX Designer              | Design          | 10003   |
| Sarah Johnson        | 10004       | Data Scientist           | Analytics       | 10004   |
| Robert Williams      | 10005       | DevOps Engineer          | Infrastructure  | 10005   |
| Emily Rodriguez      | 10006       | Marketing Manager        | Marketing       | 10006   |
| David Kumar          | 10007       | Quality Assurance Lead   | QA              | 10007   |
| Lisa Thompson        | 10008       | Business Analyst         | Strategy        | 10008   |
| Christopher Lee      | 10009       | Systems Architect        | Engineering     | 10009   |
| Jessica Martinez     | 10010       | HR Manager               | Human Resources | 10010   |

## Expected output

After batch generation completes:

```
output/
├── 10001.png              (front card for John)
├── 10002.png              (front card for Jane)
├── 10003.png              (front card for Michael)
├── ...                    (8 more PNG files)
└── bulk-id-cards.pdf      (all 10 cards stitched into single PDF)
```

Each PNG is rendered at 300 DPI equivalent (3x scale) for professional print quality.

## Testing scenarios

### Test 1: Basic batch generation (fast)

- Load template
- Import sample Excel with 5 employees
- Skip photos (leave folder empty)
- Verify PNG files created
- Verify PDF generated

**Expected time:** ~10 seconds

### Test 2: With photos

- Same as Test 1 but add 5 sample photos
- Load photo folder
- Generate batch
- Verify photos appear on cards
- Verify PDF quality

**Expected time:** ~15 seconds

### Test 3: High-volume (stress test)

- Duplicate the sample data 10x (50 employees total)
- Load photos (or skip)
- Generate batch
- Monitor progress bar
- Verify all 50 PNG files created

**Expected time:** ~60 seconds (capped at 500 records by design)

### Test 4: Photo masking

- After batch generation, check different photo styles:
  - **Square/Rectangle** — rectangular crop
  - **Perfect Circle** — circular crop
  - **Octagon** — 8-sided crop
  - **Rounded Rectangle** — corners rounded

In app: Change photo mask dropdown and regenerate.

## Troubleshooting

### "Excel import failed"

- Verify column headers match exactly: `lblName`, `lblIdNumber`, `lblRole`, `lblDepartment`, `idPhoto`
- Make sure file is `.xlsx` (not `.xls` or `.csv`)

### "Photos not found"

- Verify photo filenames match the `idPhoto` column value
- Format: `{idPhoto}.jpg` (e.g., `10001.jpg`)
- Supported formats: `.jpg`, `.jpeg`, `.png`, `.bmp`

### "Output folder is read-only"

- Right-click output folder → Properties
- Uncheck "Read-only"
- Click OK

### No photos on cards

- Check that `photos/` folder is selected (not empty)
- Verify photo filenames match ID numbers exactly
- Try with different photo mask setting

## API Field Reference

These field names are what the templates use (must match column headers):

| Field Name      | Type   | Example                            |
| --------------- | ------ | ---------------------------------- |
| `lblName`       | String | John Alexander Doe                 |
| `lblIdNumber`   | String | 10001                              |
| `lblRole`       | String | Senior Software Engineer           |
| `lblDepartment` | String | Engineering                        |
| `idPhoto`       | String | 10001 (filename without extension) |

## Next steps

Once you've verified end-to-end batch generation works:

1. **Customize template** — Edit FXML in Scene Builder
2. **Add dual-sided templates** — Create front and back FXML files
3. **Integrate with your data** — Replace sample Excel with real employee database
4. **Automate** — Schedule batch runs via Windows Task Scheduler

## Support

If something doesn't work:

1. Check the **Log** panel in the app (right side)
2. Review the error message
3. Verify all file paths and permissions
4. Try with the sample data first
5. Then test with your custom data

Good luck! 🎉
