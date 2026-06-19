@echo off
REM Excel Generator for Test Data
REM This script converts sample_employees.csv to Excel format using PowerShell

REM Check if CSV exists
if not exist "sample_employees.csv" (
    echo ERROR: sample_employees.csv not found in current directory
    pause
    exit /b 1
)

REM Convert CSV to XLSX using PowerShell
echo Converting sample_employees.csv to employee_data.xlsx...

powershell -Command ^
    "$csv = Import-Csv 'sample_employees.csv'; " ^
    "$csv | Export-Excel -Path 'employee_data.xlsx' -AutoSize -TableName 'Employees' 2>$null; " ^
    "if ($?) { Write-Host 'SUCCESS: File created as employee_data.xlsx' } else { " ^
    "Add-Type -AssemblyName OfficeOpenXml; " ^
    "$excel = New-Object OfficeOpenXml.ExcelPackage; " ^
    "$sheet = $excel.Workbook.Worksheets.Add('Employees'); " ^
    "$row = 1; " ^
    "$headers = ('lblName', 'lblIdNumber', 'lblRole', 'lblDepartment', 'idPhoto'); " ^
    "foreach ($header in $headers) { $sheet.Cells[$row, ($headers.IndexOf($header) + 1)].Value = $header }; " ^
    "$csv | Foreach-Object { $row++; $col=1; foreach ($prop in $headers) { $sheet.Cells[$row, $col].Value = $_.$prop; $col++ } }; " ^
    "$excel.SaveAs('employee_data.xlsx'); " ^
    "Write-Host 'SUCCESS: File created as employee_data.xlsx' }"

if exist "employee_data.xlsx" (
    echo.
    echo ✓ Excel file created successfully!
    echo Location: %CD%\employee_data.xlsx
) else (
    echo.
    echo MANUAL OPTION:
    echo 1. Open sample_employees.csv in Excel
    echo 2. Save As... ^> Excel Workbook (.xlsx)
    echo 3. Name it: employee_data.xlsx
)

pause
