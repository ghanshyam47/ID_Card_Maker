BATCH OUTPUT FOLDER
====================

This is where the generated ID card images and PDF will be saved.

Expected output after batch generation:

  10001.png          → High-resolution PNG for first card
  10002.png          → High-resolution PNG for second card
  ...
  10010.png          → High-resolution PNG for last card
  bulk-id-cards.pdf  → Multi-page PDF with all cards

Each PNG is rendered at 3x scale (300 DPI equivalent) for professional print quality.

The folder is automatically created if it doesn't exist.
Make sure this folder has write permissions.
