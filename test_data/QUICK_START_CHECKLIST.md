# COMPLETE TEST DATA CHECKLIST

## ✓ Your test data is ready at: `e:\IDCardMaker\test_data\`

### Folder structure

```
test_data/
├── sample_employees.csv           ← Employee data (CSV format)
├── SAMPLE_DATA_SETUP.md          ← Full setup guide
├── convert_csv_to_excel.bat      ← Auto-converter for Windows
├── photos/
│   └── README.txt                ← Put employee photos here
└── output/
    └── README.txt                ← Batch results go here
```

---

## QUICK START: 3 STEPS

### Step 1: Convert CSV to Excel

**Option A (Auto - Windows only):**

```
Double-click: convert_csv_to_excel.bat
```

**Option B (Manual):**

1. Open `sample_employees.csv` in Excel
2. Save As → Excel Workbook (.xlsx)
3. Name it: `employee_data.xlsx`
4. Save in the `test_data/` folder

### Step 2: Add sample photos (optional)

Photos are **not required** for testing. You can:

- **Leave folder empty** → Test renders cards without photos
- **Add photos** → Rename any images to match employee IDs (e.g., `10001.jpg` for employee 10001)

Supported formats: `.jpg`, `.jpeg`, `.png`, `.bmp`

### Step 3: Load and generate in app

```
1. Launch app → License: IDCMK-BULKI-DCARD-2026X-BZ
2. Load Template → demo_templates/modern_portrait_card.fxml
3. Import Excel → test_data/employee_data.xlsx
4. Choose Photo Folder → test_data/photos/
5. Choose Output Folder → test_data/output/
6. Click "Generate Batch"
```

**Expected result:**

- 10 PNG files in `output/` folder
- 1 PDF file: `bulk-id-cards.pdf`
- Progress bar shows completion

---

## SAMPLE EMPLOYEE DATA

10 test employees pre-loaded in CSV:

| ID    | Name                 | Role                     | Department      |
| ----- | -------------------- | ------------------------ | --------------- |
| 10001 | John Alexander Doe   | Senior Software Engineer | Engineering     |
| 10002 | Jane Elizabeth Smith | Product Manager          | Product         |
| 10003 | Michael Chen         | UX Designer              | Design          |
| 10004 | Sarah Johnson        | Data Scientist           | Analytics       |
| 10005 | Robert Williams      | DevOps Engineer          | Infrastructure  |
| 10006 | Emily Rodriguez      | Marketing Manager        | Marketing       |
| 10007 | David Kumar          | QA Lead                  | QA              |
| 10008 | Lisa Thompson        | Business Analyst         | Strategy        |
| 10009 | Christopher Lee      | Systems Architect        | Engineering     |
| 10010 | Jessica Martinez     | HR Manager               | Human Resources |

---

## TESTING CHECKLIST

- [ ] **Step 1:** Excel file created (`employee_data.xlsx`)
- [ ] **Step 2:** Photos folder prepared (can be empty for testing)
- [ ] **Step 3:** Output folder ready
- [ ] **Step 4:** App launched with valid license
- [ ] **Step 5:** Template loaded (modern_portrait_card.fxml)
- [ ] **Step 6:** Excel imported (shows 10 records in table preview)
- [ ] **Step 7:** Photo folder selected
- [ ] **Step 8:** Output folder selected
- [ ] **Step 9:** Batch generation started
- [ ] **Step 10:** Progress bar shows 100%
- [ ] **Step 11:** 10 PNG files generated in output/
- [ ] **Step 12:** bulk-id-cards.pdf created

---

## EXPECTED RESULTS

### Without photos:

- 10 PNG files (blank photo areas)
- 1 PDF file
- ~5-10 seconds to complete

### With photos:

- 10 PNG files (with employee photos)
- 1 PDF file
- ~15-20 seconds to complete

### File sizes (typical):

- Each PNG: 100-300 KB (high-res)
- PDF: 500 KB - 2 MB

---

## ADVANCED TESTING

### Test 1: Photo Masking Styles

1. Generate batch once (default: Rounded Rectangle)
2. Go back to dashboard
3. Change **Photo Mask** dropdown to:
   - Square/Rectangle
   - Perfect Circle
   - Octagon
4. Regenerate batch
5. Compare output

### Test 2: Scale up to 50+ records

1. Copy sample data 5x in Excel (expand to 50 rows)
2. Add photos or leave empty
3. Regenerate
4. Watch progress bar
5. Verify all 50 PNG files created

### Test 3: Custom template

1. Edit `demo_templates/modern_portrait_card.fxml` in Scene Builder
2. Change colors, layout, fonts
3. Load new template in app
4. Regenerate batch
5. Compare output

---

## TROUBLESHOOTING

| Problem                   | Solution                                                         |
| ------------------------- | ---------------------------------------------------------------- |
| Excel file won't open     | Make sure it's `.xlsx` format, not `.csv`                        |
| Photos not appearing      | Check photo filenames match IDs: `10001.jpg`, `10002.jpg`, etc.  |
| "Permission denied" error | Right-click `output/` folder → Properties → Uncheck "Read-only"  |
| Batch generation hangs    | Check log panel; verify Excel has 5 columns with correct headers |
| PDF not created           | Make sure all PNG files were generated first; check disk space   |

---

## WHAT TO DO NEXT

✓ **Basic Testing:**

- Run sample batch once (5 min)
- Verify output files created

✓ **Extended Testing:**

- Test with photos
- Try different photo masks
- Customize template

✓ **Production Use:**

- Replace sample Excel with real employee data
- Add company logo/branding to FXML template
- Set up scheduled batch runs

---

## REFERENCE FILES

All files ready to use:

- `sample_employees.csv` — 10-row employee dataset
- `convert_csv_to_excel.bat` — Auto-conversion script
- `demo_templates/modern_portrait_card.fxml` — Ready-to-use template
- `photos/` — Employee photo directory
- `output/` — Batch results folder

**Everything is configured. Just run the app and generate!** 🚀
