@echo off
echo ============================================
echo  Green Metropolis - Compilando...
echo ============================================

if not exist out mkdir out

javac -encoding UTF-8 -d out -sourcepath src ^
  src\greenmetropolis\Main.java ^
  src\greenmetropolis\GameState.java ^
  src\greenmetropolis\InputHandler.java ^
  src\greenmetropolis\GamePanel.java ^
  src\greenmetropolis\GameEngine.java ^
  src\greenmetropolis\map\Tile.java ^
  src\greenmetropolis\map\CityMap.java ^
  src\greenmetropolis\entity\Entity.java ^
  src\greenmetropolis\entity\Player.java ^
  src\greenmetropolis\entity\Trash.java ^
  src\greenmetropolis\entity\Fire.java ^
  src\greenmetropolis\entity\Tree.java ^
  src\greenmetropolis\entity\Factory.java ^
  src\greenmetropolis\entity\Vehicle.java ^
  src\greenmetropolis\ui\GameHUD.java

if %ERRORLEVEL% == 0 (
    echo.
    echo  Compilacao concluida com sucesso!
    echo  Execute run.bat para iniciar o jogo.
) else (
    echo.
    echo  ERRO na compilacao. Verifique os erros acima.
)
pause
