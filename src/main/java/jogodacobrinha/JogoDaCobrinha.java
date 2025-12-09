package jogodacobrinha;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class JogoDaCobrinha extends JPanel implements ActionListener {

    // Configurações da tela e do jogo
    private static final int LARGURA = 600;
    private static final int ALTURA = 600;
    private static final int TAMANHO_QUADRADO = 25;
    private static final int UNIDADES = (LARGURA * ALTURA) / (TAMANHO_QUADRADO * TAMANHO_QUADRADO);
    private static final int ATRASO = 100;

    // Arrays que guardam as posições do corpo da cobra
    private final int x[] = new int[UNIDADES];
    private final int y[] = new int[UNIDADES];

    private int partesCorpo = 6;
    private int macasComidas;
    private int macaX;
    private int macaY;
    private char direcao = 'R'; // U = cima, D = baixo, L = esquerda, R = direita
    private boolean rodando = false;
    private Timer timer;
    private Random random;

    // Construtor
    public JogoDaCobrinha() {
        random = new Random();
        this.setPreferredSize(new Dimension(LARGURA, ALTURA));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new LeitorTeclas());
        iniciarJogo();
    }

    // Inicia o jogo
    public void iniciarJogo() {
        novaMaca();
        rodando = true;
        timer = new Timer(ATRASO, this);
        timer.start();
    }

    // Gera uma nova maçã em posição aleatória
    public void novaMaca() {
        macaX = random.nextInt(LARGURA / TAMANHO_QUADRADO) * TAMANHO_QUADRADO;
        macaY = random.nextInt(ALTURA / TAMANHO_QUADRADO) * TAMANHO_QUADRADO;
    }

    // Desenha tudo na tela
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        desenhar(g);
    }

    public void desenhar(Graphics g) {
        if (rodando) {
            // Grade (opcional, dá efeito de quadrados)
            for (int i = 0; i < ALTURA / TAMANHO_QUADRADO; i++) {
                g.drawLine(i * TAMANHO_QUADRADO, 0, i * TAMANHO_QUADRADO, ALTURA);
                g.drawLine(0, i * TAMANHO_QUADRADO, LARGURA, i * TAMANHO_QUADRADO);
            }

            // Desenha a maçã
            g.setColor(Color.RED);
            g.fillOval(macaX, macaY, TAMANHO_QUADRADO, TAMANHO_QUADRADO);

            // Desenha a cobra
            for (int i = 0; i < partesCorpo; i++) {
                if (i == 0) {
                    g.setColor(Color.GREEN.darker());
                } else {
                    g.setColor(new Color(45, 180, 0));
                }
                g.fillRect(x[i], y[i], TAMANHO_QUADRADO, TAMANHO_QUADRADO);
            }

            // Desenha a pontuação
            g.setColor(Color.WHITE);
            g.setFont(new Font("Times New Roman", Font.BOLD, 20));
            FontMetrics fm = getFontMetrics(g.getFont());
            g.drawString("Pontuação: " + macasComidas, (LARGURA - fm.stringWidth("Pontuação: " + macasComidas)) / 2, g.getFont().getSize());
        } else {
            fimDeJogo(g);
        }
    }

    // Movimento da cobra
    public void mover() {
        for (int i = partesCorpo; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direcao) {
            case 'U': y[0] -= TAMANHO_QUADRADO; break;
            case 'D': y[0] += TAMANHO_QUADRADO; break;
            case 'L': x[0] -= TAMANHO_QUADRADO; break;
            case 'R': x[0] += TAMANHO_QUADRADO; break;
        }
    }

    // Verifica se comeu a maçã
    public void verificarMaca() {
        if (x[0] == macaX && y[0] == macaY) {
            partesCorpo++;
            macasComidas++;
            novaMaca();
        }
    }

    // Verifica colisões
    public void verificarColisoes() {
        // Com o próprio corpo
        for (int i = partesCorpo; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                rodando = false;
            }
        }

        // Paredes
        if (x[0] < 0 || x[0] >= LARGURA || y[0] < 0 || y[0] >= ALTURA) {
            rodando = false;
        }

        if (!rodando) timer.stop();
    }

    // Tela de fim de jogo
    public void fimDeJogo(Graphics g) {
        // Pontuação
        g.setColor(Color.WHITE);
        g.setFont(new Font("Times New Roman", Font.BOLD, 30));
        FontMetrics fm = getFontMetrics(g.getFont());
        g.drawString("Pontuação: " + macasComidas, (LARGURA - fm.stringWidth("Pontuação: " + macasComidas)) / 2, ALTURA / 2 - 50);

        // Mensagem de Game Over
        g.setColor(Color.RED);
        g.setFont(new Font("Times New Roman", Font.BOLD, 50));
        FontMetrics fm2 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (LARGURA - fm2.stringWidth("Game Over")) / 2, ALTURA / 2);

        // Instrução
        g.setColor(Color.WHITE);
        g.setFont(new Font("Times New Roman", Font.PLAIN, 20));
        g.drawString("Pressione ENTER para reiniciar", (LARGURA - 280) / 2, ALTURA / 2 + 50);
    }

    // Atualiza a cada ciclo do Timer
    @Override
    public void actionPerformed(ActionEvent e) {
        if (rodando) {
            mover();
            verificarMaca();
            verificarColisoes();
        }
        repaint();
    }

    // Controle por teclado
    public class LeitorTeclas extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direcao != 'R') direcao = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direcao != 'L') direcao = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if (direcao != 'D') direcao = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direcao != 'U') direcao = 'D';
                    break;
                case KeyEvent.VK_ENTER:
                    if (!rodando) reiniciar();
                    break;
            }
        }
    }

    // Reinicia o jogo
    public void reiniciar() {
        partesCorpo = 6;
        macasComidas = 0;
        direcao = 'R';
        x[0] = LARGURA / 2;
        y[0] = ALTURA / 2;
        for (int i = 1; i < partesCorpo; i++) {
            x[i] = x[0] - i * TAMANHO_QUADRADO;
            y[i] = y[0];
        }
        novaMaca();
        rodando = true;
        timer = new Timer(ATRASO, this);
        timer.start();
    }

    // Método principal (main)
    public static void main(String[] args) {
        JFrame frame = new JFrame("Jogo da Cobrinha");
        JogoDaCobrinha jogo = new JogoDaCobrinha();
        frame.add(jogo);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
