@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d cikti AnaEkran.java StockManager.java Product.java model\StockBatch.java && java -cp cikti AnaEkran
pause
