SAMPLE PHOTOS FOLDER
=====================

Place employee photos here with filenames matching the ID numbers.

Example:
  10001.jpg  → Photo for employee with lblIdNumber "10001"
  10002.jpg  → Photo for employee with lblIdNumber "10002"
  etc.

Supported formats: .jpg, .jpeg, .png, .bmp

If no photos are found, the app will render card templates with blank photo areas (still tests the batch generation).

For testing without real photos, you can:
  1. Leave this folder empty (tests batch without photos)
  2. Copy any images and rename them to match IDs
  3. Use placeholder images or screenshots

The batch generator will skip missing photos gracefully and continue with other records.
