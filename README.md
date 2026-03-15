# Green Metropolis 🌿

Jogo educativo ambiental desenvolvido em Java com Swing para trabalho universitário.

## Estrutura do Projeto

```
GreenMetropolis/
├── src/
│   └── greenmetropolis/
│       ├── Main.java           # Entry point, constantes globais
│       ├── GameState.java      # Enum: PLAYING, GAME_OVER, WIN
│       ├── InputHandler.java   # Captura de teclado
│       ├── GamePanel.java      # JPanel + game loop (60 FPS)
│       ├── GameEngine.java     # Lógica central do jogo
│       ├── map/
│       │   ├── Tile.java       # Célula individual do grid
│       │   └── CityMap.java    # Mapa 2D da cidade
│       ├── entity/
│       │   ├── Entity.java     # Classe abstrata base
│       │   ├── Player.java     # Jogador
│       │   ├── Trash.java      # Lixo (poluição +1)
│       │   ├── Fire.java       # Incêndio (poluição +4, espalha)
│       │   ├── Tree.java       # Árvore (poluição -2)
│       │   ├── Factory.java    # Fábrica (poluição +3)
│       │   └── Vehicle.java    # Veículo autônomo (poluição +2)
│       └── ui/
│           └── GameHUD.java    # Painel de estatísticas
├── out/                        # Classes compiladas (gerado automaticamente)
├── compile.bat                 # Script de compilação (Windows)
├── run.bat                     # Script de execução (Windows)
└── README.md
```

## Como Executar

### Opção 1 – Linha de Comando (Windows)

```bat
cd C:\Users\PICHAU\Desktop\eco-patrol\GreenMetropolis
compile.bat
run.bat
```

### Opção 2 – IntelliJ IDEA

1. **File → Open** → selecione a pasta `GreenMetropolis`
2. Clique com botão direito em `src` → **Mark Directory as → Sources Root**
3. Abra `src/greenmetropolis/Main.java`
4. Clique no botão ▶ (Run) ao lado do método `main`

### Opção 3 – Eclipse

1. **File → New → Java Project** → desmarque "Use default location" → aponte para `GreenMetropolis`
2. Clique com botão direito no projeto → **Build Path → Configure Build Path**
3. Em **Source**, adicione `src` como pasta de origem
4. Abra `Main.java` → **Run → Run As → Java Application**

### Opção 4 – javac Manual

```bash
# No diretório GreenMetropolis/
mkdir out
javac -d out -sourcepath src src/greenmetropolis/Main.java
java -cp out greenmetropolis.Main
```

> **Requisito**: Java 8 ou superior instalado e no PATH.

## Controles

| Tecla          | Ação                                              |
|----------------|---------------------------------------------------|
| W / ↑          | Mover para cima                                   |
| S / ↓          | Mover para baixo                                  |
| A / ←          | Mover para esquerda                               |
| D / →          | Mover para direita                                |
| **Space / E**  | Agir: resolver problema próximo ou plantar árvore |
| **R**          | Reiniciar (nas telas Game Over / Vitória)         |

## Mecânicas

| Entidade     | Poluição/tick | Pontos ao resolver |
|--------------|---------------|--------------------|
| Lixo (Trash) | +1            | +20                |
| Fogo (Fire)  | +4 + espalha  | +50                |
| Fábrica      | +3            | +40                |
| Veículo      | +2, se move   | +30                |
| Árvore       | -2 (reduz!)   | +10 ao plantar     |

- **Meta**: 500 pontos → Vitória
- **Derrota**: Poluição chega a 100%
