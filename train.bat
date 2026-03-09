@echo off
echo ============================================
echo   KrishiDrishti - Model Training
echo ============================================

cd /d "D:\Software\Projects\KrishiDrishti"

:: Activate the virtual environment
call tf210-env\Scripts\activate.bat

:: Run training
python train_model_local.py --dataset "D:\Software\Projects\KrishiDrishti\dataset\plantvillage dataset\color"

echo.
echo ============================================
echo   Training Complete!
echo   Copy output\plant_disease_model.tflite
echo   and output\labels.txt to
echo   app\src\main\assets\
echo ============================================
pause
