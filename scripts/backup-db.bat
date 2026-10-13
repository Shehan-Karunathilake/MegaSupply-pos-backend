@echo off
REM ===================================================================
REM  Daily backup of the POS MySQL database (Windows).
REM  - Saves a dated .sql file in BACKUP_DIR and deletes backups older than 14 days.
REM  - The MySQL password is read from the environment variable MYSQL_PWD.
REM    Do NOT type the password into this file.
REM  - mysqldump must be on the PATH (it is in the MySQL "bin" folder).
REM ===================================================================
setlocal

set DB_NAME=mega_supply_db
set DB_USER=root
set BACKUP_DIR=C:\pos-backups

if not exist "%BACKUP_DIR%" mkdir "%BACKUP_DIR%"

for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyy-MM-dd_HH-mm"') do set STAMP=%%i
set TARGET=%BACKUP_DIR%\%DB_NAME%_%STAMP%.sql

mysqldump --single-transaction --routines -u %DB_USER% %DB_NAME% > "%TARGET%"
if errorlevel 1 (
    echo BACKUP FAILED
    del "%TARGET%" 2>nul
    exit /b 1
)

REM Remove backups older than 14 days
forfiles /p "%BACKUP_DIR%" /m *.sql /d -14 /c "cmd /c del @path" 2>nul

echo Backup finished: %TARGET%
endlocal
