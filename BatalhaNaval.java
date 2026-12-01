// Importa todas as classes do pacote java.awt (cores, fontes, layouts, eventos gráficos, etc.).
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

// Declara a classe principal BatalhaNaval herdando de JFrame (janela da aplicação desktop).
public class BatalhaNaval extends JFrame {
    // Define a cor azul padrão da água caso a imagem de fundo não seja encontrada.
    private static final Color MAR = new Color(105,174,205);
    // Define a cor azul-claro do fundo geral da janela.
    private static final Color FUNDO = new Color(232,243,249);
    // Declara variáveis de controle do jogo: tamanho da grade, limite de tiros, tiros usados, acertos, total de partes e navios afundados.
    private int tamanho, limiteTiros, tirosUsados, acertos, totalPartes, naviosAfundados;
    // Matriz bidimensional que guarda a referência da embarcação posicionada em cada célula (ou null se for água).
    private Embarcacao[][] tabuleiro;
    // Matriz booleana que registra quais posições do tabuleiro já foram atacadas pelo jogador.
    private boolean[][] atacadas;
    // Indica se a partida atual já chegou ao fim (vitória ou derrota).
    private boolean finalizado;
    // Gerador de números aleatórios usado para embaralhar o posicionamento dos navios.
    private final Random random = new Random();
    // Rótulo principal centralizado com o título do jogo.
    private final JLabel titulo = new JLabel("BATALHA NAVAL", SwingConstants.CENTER);
    // Rótulo centralizado para exibir estatísticas da partida (nível, tiros, navios afundados).
    private final JLabel info = new JLabel("", SwingConstants.CENTER);
    // Rótulo centralizado para exibir mensagens de feedback ao jogador durante a partida.
    private final JLabel mensagem = new JLabel("Escolha um nivel para comecar.", SwingConstants.CENTER);
    // Painel que conterá a grade de botões (casas) do tabuleiro.
    private final JPanel grade = new JPanel();
    // Armazena a textura (tile) da água carregada para o fundo das casas do tabuleiro.
    private java.awt.image.BufferedImage imagemFundo;
    // Mapa que associa o nome de cada embarcação ao seu vetor de imagens (quadros/partes).
    private final Map<String, java.awt.image.BufferedImage[]> sprites = new HashMap<>();
    // Constante que define a resolução base (64x64 pixels) de cada célula/tile.
    private static final int TILE = 64;

    // Construtor da classe BatalhaNaval: configura a janela, carrega recursos e inicia o fluxo do jogo.
    public BatalhaNaval() {
        // Chama o construtor da superclasse JFrame definindo o título da barra da janela.
        super("Batalha Naval");
        // Configura o encerramento completo do programa ao fechar a janela.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Define o tamanho inicial padrão da janela (780x760 pixels).
        setSize(780,760);
        // Define o tamanho mínimo permitido para redimensionamento da janela.
        setMinimumSize(new Dimension(620,620));
        // Centraliza a janela na tela do monitor.
        setLocationRelativeTo(null);
        // Carrega o ícone da janela.
        carregarIcone();
        // Carrega a imagem de textura da água.
        carregarFundo();
        // Carrega os sprites (imagens das partes) de todas as embarcações.
        carregarSprites();

        // Instancia o painel principal personalizado que pinta a cor de fundo.
        BackgroundPanel painelPrincipal = new BackgroundPanel();
        // Define o layout do painel principal como BorderLayout com espaçamento de 10px.
        painelPrincipal.setLayout(new BorderLayout(10,10));
        // Define o painel principal como o contêiner de conteúdo da janela.
        setContentPane(painelPrincipal);

        // Cria o painel superior com layout de grade de 3 linhas e 1 coluna para os textos.
        JPanel topo = new JPanel(new GridLayout(3,1,4,4));
        // Torna o painel superior transparente para mostrar o fundo da janela.
        topo.setOpaque(false);
        // Adiciona margens internas (padding) ao painel superior.
        topo.setBorder(BorderFactory.createEmptyBorder(14,12,8,12));
        // Configura a fonte do título (Arial, negrito, tamanho 29).
        titulo.setFont(new Font("Arial",Font.BOLD,29));
        // Configura a cor do texto do título em azul-escuro.
        titulo.setForeground(new Color(18,54,79));
        // Configura a fonte das informações da partida (Arial, negrito, tamanho 15).
        info.setFont(new Font("Arial",Font.BOLD,15));
        // Configura a cor do texto de informações.
        info.setForeground(new Color(35,75,105));
        // Configura a fonte da mensagem de status (Arial, normal, tamanho 15).
        mensagem.setFont(new Font("Arial",Font.PLAIN,15));
        // Adiciona os três rótulos ao painel superior.
        topo.add(titulo); topo.add(info); topo.add(mensagem);
        // Adiciona o painel superior na região norte (topo) da janela.
        add(topo,BorderLayout.NORTH);

        // Torna o painel da grade transparente.
        grade.setOpaque(false);
        // Adiciona uma margem interna de 4px em todos os lados da grade.
        grade.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        // Define o tamanho preferencial inicial da grade como 480x480 pixels.
        grade.setPreferredSize(new Dimension(480, 480));

        // Cria um painel central usando GridBagLayout para manter a grade centralizada.
        JPanel painelCentral = new JPanel(new GridBagLayout());
        // Torna o painel central transparente.
        painelCentral.setOpaque(false);
        // Adiciona a grade dentro do painel central.
        painelCentral.add(grade);
        // Adiciona um ouvinte de eventos para detectar quando o painel central for redimensionado.
        painelCentral.addComponentListener(new java.awt.event.ComponentAdapter() {
            // Sobrescreve o método acionado toda vez que o tamanho do painel muda.
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                // Calcula o maior lado quadrado possível descontando 24px de margem.
                int lado = Math.min(painelCentral.getWidth() - 24,
                                    painelCentral.getHeight() - 24);
                // Garante que o tamanho calculado seja positivo antes de aplicar.
                if (lado > 0) {
                    // Atualiza o tamanho preferencial da grade para manter proporção quadrada.
                    grade.setPreferredSize(new Dimension(lado, lado));
                    // Solicita a revalidação do layout da grade.
                    grade.revalidate();
                }
            }
        });
        // Adiciona o painel central no centro da janela.
        add(painelCentral, BorderLayout.CENTER);

        // Cria o painel de rodapé.
        JPanel rodape = new JPanel();
        // Torna o rodapé transparente.
        rodape.setOpaque(false);
        // Cria o botão para iniciar uma nova partida.
        JButton novo = new JButton("Novo jogo");
        // Associa o clique do botão ao método de escolha de nível.
        novo.addActionListener(e -> escolherNivel());
        // Adiciona o botão ao painel de rodapé.
        rodape.add(novo);
        // Adiciona o rodapé na região sul (base) da janela.
        add(rodape,BorderLayout.SOUTH);

        // Abre a caixa de diálogo para o jogador escolher a dificuldade inicial.
        escolherNivel();
        // Torna a janela visível na tela.
        setVisible(true);
        // Maximiza a janela para ocupar toda a tela.
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // Método responsável por carregar e definir o ícone da janela.
    private void carregarIcone() {
        // Tenta carregar a imagem "Icon.png".
        Image imagem = carregarImagem("Icon.png");
        // Se a imagem for encontrada, define-a como ícone do JFrame.
        if (imagem != null) setIconImage(imagem);
        // Caso contrário, exibe um aviso no console.
        else System.out.println("Icon.png nao encontrado na pasta Images.");
    }

    // Método auxiliar que busca uma imagem no sistema de arquivos ou nos recursos empacotados (classpath).
    private java.awt.image.BufferedImage carregarImagem(String nome) {
        // Lista de caminhos relativos possíveis onde a imagem pode estar armazenada.
        String[] caminhos = {"Images/" + nome, "images/" + nome, nome};
        // Percorre cada caminho possível.
        for (String caminho : caminhos) {
            try {
                // Tenta localizar o arquivo diretamente no disco.
                java.io.File f = new java.io.File(caminho);
                // Se existir como arquivo válido, lê e retorna a imagem.
                if (f.isFile()) return javax.imageio.ImageIO.read(f);
                // Tenta localizar o arquivo dentro dos recursos internos do JAR/classpath.
                java.net.URL url = getClass().getResource("/" + caminho);
                // Se encontrado nos recursos, lê e retorna a imagem.
                if (url != null) return javax.imageio.ImageIO.read(url);
            } catch (Exception ex) { /* Ignora erro de leitura e tenta o próximo caminho */ }
        }
        // Retorna null caso a imagem não seja encontrada em nenhum caminho.
        return null;
    }

    // Método que carrega os sprites de todas as categorias de embarcações no mapa.
    private void carregarSprites() {
        // Carrega 1 quadro para o Submarino.
        sprites.put("Submarino", carregarQuadros("Submarino", 1));
        // Carrega 2 quadros para o Destróier.
        sprites.put("Destroier", carregarQuadros("Destroier", 2));
        // Carrega 3 quadros para o Cruzador.
        sprites.put("Cruzador", carregarQuadros("Cruzador", 3));
        // Carrega 4 quadros para o Encouraçado.
        sprites.put("Encouracado", carregarQuadros("Encouracado", 4));
        // Carrega 5 quadros para o Porta-aviões.
        sprites.put("Porta-avioes", carregarQuadros("PortaAvioes", 5));
    }

    // Carrega sequencialmente as imagens individuais (partes) de uma embarcação.
    private java.awt.image.BufferedImage[] carregarQuadros(String nome, int quantidade) {
        // Cria o vetor para armazenar todas as partes da embarcação.
        java.awt.image.BufferedImage[] quadros = new java.awt.image.BufferedImage[quantidade];
        // Itera de 0 até a quantidade de partes do navio.
        for (int i = 0; i < quantidade; i++) {
            // Carrega o arquivo no formato "Partes/Nome_Indice.png" (começando em 1).
            quadros[i] = carregarImagem("Partes/" + nome + "_" + (i + 1) + ".png");
            // Se alguma parte não for encontrada, exibe um alerta no console.
            if (quadros[i] == null) {
                System.out.println("ATENCAO: quadro nao encontrado: Images/Partes/"
                    + nome + "_" + (i + 1) + ".png");
            }
        }
        // Retorna o vetor de imagens carregadas.
        return quadros;
    }

    // Retorna a imagem exata da parte do navio correspondente à coordenada (l, c), rotacionando se estiver na vertical.
    private java.awt.image.BufferedImage obterParte(Embarcacao navio, int l, int c) {
        // Busca o vetor de sprites correspondente ao nome da embarcação.
        java.awt.image.BufferedImage[] partes = sprites.get(navio.nome);
        // Retorna null se não houver sprites carregados para essa embarcação.
        if (partes == null || partes.length == 0) return null;

        // Calcula o índice da parte do navio com base na diferença entre a posição atual e a posição inicial.
        int indice = navio.horizontal
            ? c - navio.colunaInicial
            : l - navio.linhaInicial;
        // Verifica se o índice calculado está dentro dos limites válidos do vetor.
        if (indice < 0 || indice >= partes.length) return null;

        // Obtém a imagem correspondente à parte do navio.
        java.awt.image.BufferedImage parte = partes[indice];
        // Retorna null se a imagem específica estiver ausente.
        if (parte == null) return null;
        // Se o navio estiver posicionado na horizontal, retorna a imagem original sem rotação.
        if (navio.horizontal) return parte;

        // Cria uma nova imagem transparente de tamanho TILE x TILE para desenhar a versão rotacionada.
        java.awt.image.BufferedImage rotacionada = new java.awt.image.BufferedImage(
            TILE, TILE, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        // Obtém o contexto gráfico 2D da nova imagem.
        Graphics2D g = rotacionada.createGraphics();
        // Configura interpolação por vizinho mais próximo para preservar o estilo pixel art sem borrões.
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        // Rotaciona o contexto gráfico em 90 graus (PI/2 radianos) em torno do centro do tile.
        g.rotate(Math.PI / 2, TILE / 2.0, TILE / 2.0);
        // Desenha a parte original no contexto rotacionado.
        g.drawImage(parte, 0, 0, null);
        // Libera os recursos do contexto gráfico.
        g.dispose();
        // Retorna a imagem rotacionada para exibição vertical.
        return rotacionada;
    }

    // Redimensiona uma imagem para a largura (w) e altura (h) especificadas mantendo a nitidez pixelada.
    private java.awt.image.BufferedImage redimensionar(java.awt.image.BufferedImage src, int w, int h) {
        // Cria uma imagem de destino com suporte a transparência (ARGB).
        java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(
            w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        // Obtém o contexto gráfico 2D da imagem de destino.
        Graphics2D g = out.createGraphics();
        // Aplica interpolação por vizinho mais próximo para evitar serrilhado borrado.
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        // Desenha a imagem original escalada para as novas dimensões.
        g.drawImage(src, 0, 0, w, h, null);
        // Libera os recursos gráficos.
        g.dispose();
        // Retorna a imagem redimensionada.
        return out;
    }

    // Carrega a textura da água utilizada como fundo padrão de cada célula do tabuleiro.
    private void carregarFundo() {
        // Tenta carregar o arquivo principal "Tileset3.png".
        imagemFundo = carregarImagem("Tileset3.png");
        // Caso não encontre, tenta carregar o arquivo alternativo "Tileset.png".
        if (imagemFundo == null) imagemFundo = carregarImagem("Tileset.png");
        // Se uma das imagens foi encontrada:
        if (imagemFundo != null) {
            // Redimensiona a textura para o tamanho padrão TILE x TILE (64x64).
            imagemFundo = redimensionar(imagemFundo, TILE, TILE);
            // Informa no console que a textura foi carregada.
            System.out.println("Tile de agua carregada: Tileset3.png");
        } else {
            // Informa no console caso nenhuma textura tenha sido encontrada.
            System.out.println("ATENCAO: Tileset3.png nao encontrado em Images.");
        }
    }

    // Compõe a imagem final de uma célula (l, c), combinando água, parte do navio (se visível) ou marca de tiro na água.
    private java.awt.image.BufferedImage criarImagemCelula(int l, int c) {
        // Cria uma imagem base de 64x64 pixels para a célula.
        java.awt.image.BufferedImage celula = new java.awt.image.BufferedImage(
            TILE, TILE, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        // Obtém o contexto gráfico para desenhar na célula.
        Graphics2D g = celula.createGraphics();
        // Configura renderização pixelada (vizinho mais próximo).
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Desenha a textura de água se disponível, ou preenche com a cor sólida MAR.
        if (imagemFundo != null) {
            g.drawImage(imagemFundo, 0, 0, TILE, TILE, null);
        } else {
            g.setColor(MAR);
            g.fillRect(0, 0, TILE, TILE);
        }

        // Obtém a embarcação presente nessa posição (pode ser null).
        Embarcacao navio = tabuleiro[l][c];
        // Define se o navio deve ser desenhado (existe navio E a casa foi atacada OU o jogo terminou).
        boolean mostrarNavio = navio != null && (atacadas[l][c] || finalizado);
        // Se o navio deve ser exibido:
        if (mostrarNavio) {
            // Obtém o sprite correspondente àquela parte do navio.
            java.awt.image.BufferedImage parte = obterParte(navio, l, c);
            // Se o sprite existir, desenha-o sobre a água.
            if (parte != null) g.drawImage(parte, 0, 0, TILE, TILE, null);
        // Caso contrário, se a casa já foi atacada (e não havia navio):
        } else if (atacadas[l][c]) {
            // Define a cor branca translúcida para o preenchimento do respingo na água.
            g.setColor(new Color(225, 250, 255, 225));
            // Desenha um círculo preenchido no centro da célula representando o tiro na água.
            g.fillOval(25, 25, 14, 14);
            // Define a cor azul-escura para o contorno do respingo.
            g.setColor(new Color(20, 91, 125, 230));
            // Desenha a borda do círculo de respingo.
            g.drawOval(25, 25, 14, 14);
        }

        // Libera o contexto gráfico da célula.
        g.dispose();
        // Retorna a imagem composta da célula.
        return celula;
    }

    // Classe interna que representa cada botão/casa clicável do tabuleiro com desenho personalizado.
    private class CasaButton extends JButton {
        // Imagem atual atribuída a esta célula.
        private java.awt.image.BufferedImage imagem;

        // Construtor do botão da célula: remove estilos padrão do Swing para exibir apenas a arte.
        CasaButton() {
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setMargin(new Insets(0, 0, 0, 0));
        }

        // Atualiza a imagem da célula e solicita o redesenho do botão.
        void setImagemCelula(java.awt.image.BufferedImage imagem) {
            this.imagem = imagem;
            repaint();
        }

        // Sobrescreve o método de pintura do componente para desenhar a imagem escalada e a borda da grade.
        @Override
        protected void paintComponent(Graphics g) {
            // Cria uma cópia segura do contexto gráfico 2D.
            Graphics2D g2 = (Graphics2D) g.create();
            // Mantém a interpolação pixelada ao esticar a imagem para o tamanho atual do botão.
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            // Desenha a imagem da célula ocupando toda a largura e altura do botão (ou cor MAR como fallback).
            if (imagem != null) {
                g2.drawImage(imagem, 0, 0, getWidth(), getHeight(), null);
            } else {
                g2.setColor(MAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            // Define a cor da borda da célula.
            g2.setColor(new Color(20, 66, 91, 210));
            // Define a espessura da linha da borda como 1.2 pixels.
            g2.setStroke(new BasicStroke(1.2f));
            // Desenha o retângulo da borda ao redor da célula.
            g2.drawRect(0, 0, Math.max(0, getWidth() - 1), Math.max(0, getHeight() - 1));
            // Libera a cópia do contexto gráfico.
            g2.dispose();
        }
    }

    // Painel personalizado utilizado como fundo principal da janela.
    private class BackgroundPanel extends JPanel {
        // Sobrescreve paintComponent para preencher todo o painel com a cor FUNDO.
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(FUNDO);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // Exibe uma janela modal para o jogador selecionar o nível de dificuldade.
    private void escolherNivel() {
        // Define os textos dos botões de opção.
        String[] opcoes = {"Facil - 6 x 6 (30 tiros)", "Dificil - 8 x 8 (40 tiros)"};
        // Exibe o diálogo de opções e captura o índice escolhido.
        int escolha = JOptionPane.showOptionDialog(this,
            "Encontre toda a frota antes que os tiros acabem.",
            "Escolha a dificuldade", JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        // Se o usuário fechar a janela no "X", assume o nível Fácil (índice 0) por padrão.
        if (escolha == JOptionPane.CLOSED_OPTION) escolha = 0;
        // Define o tamanho do tabuleiro (6x6 para Fácil, 8x8 para Difícil).
        tamanho = escolha == 0 ? 6 : 8;
        // Define o limite de munição (30 tiros para Fácil, 40 tiros para Difícil).
        limiteTiros = escolha == 0 ? 30 : 40;
        // Inicia uma nova partida com os parâmetros escolhidos.
        iniciarJogo();
    }

    // Reinicia todas as variáveis de estado, posiciona os navios e desenha o tabuleiro.
    private void iniciarJogo() {
        // Zera todos os contadores da partida.
        tirosUsados=acertos=totalPartes=naviosAfundados=0;
        // Marca que a partida está em andamento.
        finalizado=false;
        // Inicializa a matriz do tabuleiro com as dimensões escolhidas.
        tabuleiro = new Embarcacao[tamanho][tamanho];
        // Inicializa a matriz de controle de tiros disparados.
        atacadas = new boolean[tamanho][tamanho];
        // Cria a lista de embarcações correspondente ao tamanho do tabuleiro.
        List<Embarcacao> frota = criarFrota();
        // Soma o tamanho de todas as embarcações para saber quantos acertos são necessários para vencer.
        for (Embarcacao e : frota) totalPartes += e.tamanho;
        // Ordena a frota do maior navio para o menor (facilita o algoritmo de posicionamento).
        frota.sort((a,b) -> Integer.compare(b.tamanho,a.tamanho));
        // Tenta posicionar toda a frota recursivamente; se falhar, exibe erro e aborta.
        if (!posicionarFrota(frota,0)) {
            JOptionPane.showMessageDialog(this,"Nao foi possivel posicionar a frota.");
            return;
        }
        // Restaura o texto do título.
        titulo.setText("BATALHA NAVAL");
        // Atualiza a mensagem inicial de instrução.
        mensagem.setText("Clique em uma casa para disparar. Boa sorte!");
        // Atualiza o painel superior de estatísticas.
        atualizarInfo();
        // Constrói visualmente os botões do tabuleiro na tela.
        desenharTabuleiro();
    }

    // Cria e retorna a lista de embarcações de acordo com a dificuldade (6x6 ou 8x8).
    private List<Embarcacao> criarFrota() {
        // Instancia a lista vazia de embarcações.
        List<Embarcacao> f = new ArrayList<>();
        // Se for tabuleiro 6x6 (Fácil), adiciona a frota menor.
        if (tamanho==6) {
            adicionar(f,"Submarino",1,4); adicionar(f,"Destroier",2,2);
            adicionar(f,"Cruzador",3,1); adicionar(f,"Encouracado",4,1);
            adicionar(f,"Porta-avioes",5,1);
        // Caso contrário (tabuleiro 8x8 - Difícil), adiciona uma frota maior.
        } else {
            adicionar(f,"Submarino",1,6); adicionar(f,"Destroier",2,2);
            adicionar(f,"Cruzador",3,2); adicionar(f,"Encouracado",4,2);
            adicionar(f,"Porta-avioes",5,1);
        }
        // Retorna a frota montada.
        return f;
    }

    // Método auxiliar que instancia e adiciona 'qtd' embarcações de determinado tipo na lista.
    private void adicionar(List<Embarcacao> f,String nome,int tam,int qtd) {
        for(int i=0;i<qtd;i++) f.add(new Embarcacao(nome,tam));
    }

    // Posiciona toda a frota no tabuleiro usando tentativa e erro (backtracking) aleatório.
    private boolean posicionarFrota(List<Embarcacao> f,int indice) {
        // Caso base: se todos os navios da lista já foram posicionados, retorna sucesso (true).
        if(indice==f.size()) return true;
        // Obtém a embarcação atual a ser posicionada.
        Embarcacao navio=f.get(indice);
        // Cria uma lista com todas as posições e orientações possíveis no tabuleiro.
        List<Posicao> tentativas=new ArrayList<>();
        for(int l=0;l<tamanho;l++) for(int c=0;c<tamanho;c++) {
            tentativas.add(new Posicao(l,c,true));  // Horizontal
            tentativas.add(new Posicao(l,c,false)); // Vertical
        }
        // Embaralha aleatoriamente a ordem das tentativas.
        Collections.shuffle(tentativas,random);
        // Testa cada posição candidata.
        for(Posicao p:tentativas) {
            // Se o navio não couber nessa posição ou colidir com outro, pula para a próxima.
            if(!cabe(navio,p)) continue;
            // Ocupa as células do tabuleiro com este navio.
            marcar(navio,p,true);
            // Chama recursivamente para posicionar o próximo navio; se der certo, retorna true.
            if(posicionarFrota(f,indice+1)) return true;
            // Se não foi possível posicionar os navios seguintes, desfaz a marcação (backtrack).
            marcar(navio,p,false);
        }
        // Retorna false se nenhuma posição válida foi encontrada para este navio.
        return false;
    }

    // Verifica se uma embarcação cabe no tabuleiro a partir da posição 'p' sem ultrapassar bordas ou sobrepor outros navios.
    private boolean cabe(Embarcacao e,Posicao p) {
        // Percorre todas as células que o navio ocuparia.
        for(int i=0;i<e.tamanho;i++) {
            // Calcula a linha e coluna da i-ésima parte do navio.
            int l=p.linha+(p.horizontal?0:i), c=p.coluna+(p.horizontal?i:0);
            // Retorna false se sair dos limites da matriz ou se a célula já estiver ocupada.
            if(l>=tamanho || c>=tamanho || tabuleiro[l][c]!=null) return false;
        }
        // Retorna true se todas as células estiverem livres e dentro dos limites.
        return true;
    }

    // Preenche ou limpa as células do tabuleiro correspondentes a uma embarcação na posição 'p'.
    private void marcar(Embarcacao e,Posicao p,boolean ocupar) {
        // Percorre o comprimento do navio.
        for(int i=0;i<e.tamanho;i++) {
            // Calcula a coordenada (l, c) de cada parte.
            int l=p.linha+(p.horizontal?0:i), c=p.coluna+(p.horizontal?i:0);
            // Atribui a referência do navio se ocupar==true, ou null se estiver desfazendo o posicionamento.
            tabuleiro[l][c]=ocupar?e:null;
            // Atualiza os dados de orientação e origem dentro do objeto Embarcacao.
            if (ocupar) { e.horizontal=p.horizontal; e.linhaInicial=p.linha; e.colunaInicial=p.coluna; }
        }
    }

    // Constrói e atualiza visualmente a grade de botões do tabuleiro na interface gráfica.
    private void desenharTabuleiro() {
        // Remove todos os botões anteriores da grade.
        grade.removeAll();
        // Define o layout da grade como matriz quadrada com espaçamento de 3px entre células.
        grade.setLayout(new GridLayout(tamanho, tamanho, 3, 3));
        // Percorre todas as linhas e colunas do tabuleiro.
        for (int l = 0; l < tamanho; l++) for (int c = 0; c < tamanho; c++) {
            // Guarda as coordenadas em variáveis finais para uso dentro da expressão lambda.
            final int linha = l, coluna = c;
            // Instancia um novo botão personalizado para a casa.
            CasaButton casa = new CasaButton();
            // Define a imagem inicial da célula.
            casa.setImagemCelula(criarImagemCelula(l, c));
            // Define a dica flutuante (tooltip) exibindo linha e coluna ao passar o mouse.
            casa.setToolTipText("Linha " + (l + 1) + ", coluna " + (c + 1));

            // Se a casa já foi atacada ou o jogo acabou, desabilita o clique no botão.
            if (atacadas[l][c] || finalizado) {
                casa.setEnabled(false);
            // Caso contrário, registra o evento de clique para disparar nessa coordenada.
            } else {
                casa.addActionListener(e -> disparar(linha, coluna, casa));
            }
            // Adiciona o botão da casa ao painel da grade.
            grade.add(casa);
        }
        // Recalcula o layout da grade.
        grade.revalidate();
        // Redesenha a grade na tela.
        grade.repaint();
    }

    // Atualiza a imagem de um botão específico após um disparo.
    private void mostrarResultado(CasaButton casa, int l, int c) {
        casa.setImagemCelula(criarImagemCelula(l, c));
    }

    // Processa a lógica de ataque quando o jogador clica em uma casa (l, c).
    private void disparar(int l,int c,CasaButton casa) {
        // Ignora o clique se o jogo já terminou ou se a casa já havia sido atacada.
        if(finalizado || atacadas[l][c]) return;
        // Marca a casa como atacada e incrementa o contador de tiros usados.
        atacadas[l][c]=true; tirosUsados++;
        // Verifica se existe alguma embarcação na posição atacada.
        Embarcacao navio=tabuleiro[l][c];
        // Se for null, o jogador acertou apenas a água.
        if(navio==null) {
            mensagem.setText("Tiro na agua!");
            casa.setImagemCelula(criarImagemCelula(l,c));
            JOptionPane.showMessageDialog(this,"Tiro na agua!");
        // Caso contrário, atingiu uma embarcação.
        } else {
            // Incrementa os acertos individuais do navio e o total de acertos do jogador.
            navio.acertos++; acertos++;
            // Revela a parte atingida do navio no botão clicado.
            mostrarResultado(casa,l,c);
            // Verifica se todas as partes desse navio foram atingidas (navio afundado).
            if(navio.acertos==navio.tamanho) {
                naviosAfundados++;
                mensagem.setText("Afundou: "+navio.nome+"!");
                JOptionPane.showMessageDialog(this,"Voce afundou o "+navio.nome+"!");
            // Caso ainda restem partes intactas no navio atingido:
            } else {
                mensagem.setText("Acertou! Embarcacao: "+navio.nome+".");
                JOptionPane.showMessageDialog(this,"Acertou! Embarcacao: "+navio.nome+".");
            }
        }
        // Desabilita o botão para impedir novos disparos na mesma casa.
        casa.setEnabled(false);
        // Atualiza o placar no topo da janela.
        atualizarInfo();
        // Verifica condição de vitória (todas as partes da frota encontradas).
        if(acertos==totalPartes) finalizar(true);
        // Verifica condição de derrota (munição esgotada).
        else if(tirosUsados>=limiteTiros) finalizar(false);
    }

    // Atualiza o texto do rótulo de informações com os dados atuais da partida.
    private void atualizarInfo() {
        info.setText("Nivel "+(tamanho==6?"Facil":"Dificil")
            +"  |  Tabuleiro "+tamanho+" x "+tamanho
            +"  |  Tiros: "+tirosUsados+"/"+limiteTiros
            +"  |  Restantes: "+(limiteTiros-tirosUsados)
            +"  |  Navios afundados: "+naviosAfundados);
    }

    // Encerra a partida, revela o tabuleiro completo e exibe a mensagem final de vitória ou derrota.
    private void finalizar(boolean venceu) {
        // Define o estado do jogo como finalizado.
        finalizado=true;
        // Redesenha o tabuleiro inteiro (revelando todos os navios que não foram encontrados).
        desenharTabuleiro();
        // Exibe os feedbacks apropriados conforme o resultado da partida.
        if(venceu) {
            mensagem.setText("VITORIA! Voce encontrou toda a frota.");
            JOptionPane.showMessageDialog(this,"Parabens! Voce venceu em "+tirosUsados+" tiros.");
        } else {
            mensagem.setText("FIM DE JOGO! Seus tiros acabaram.");
            JOptionPane.showMessageDialog(this,"Seus tiros acabaram. Os navios restantes foram revelados.");
        }
    }

    // Classe interna que representa os dados de cada embarcação no jogo.
    private static class Embarcacao {
        // Nome da embarcação, tamanho em células, quantidade de acertos sofridos, orientação e coordenadas iniciais.
        final String nome; final int tamanho; int acertos; boolean horizontal=true; int linhaInicial,colunaInicial;
        // Construtor da embarcação.
        Embarcacao(String nome,int tamanho) { this.nome=nome; this.tamanho=tamanho; }
    }

    // Classe interna auxiliar que representa uma coordenada candidato (linha, coluna e orientação) para posicionamento.
    private static class Posicao {
        final int linha,coluna; final boolean horizontal;
        // Construtor da posição.
        Posicao(int linha,int coluna,boolean horizontal) {
            this.linha=linha; this.coluna=coluna; this.horizontal=horizontal;
        }
    }

    // Ponto de entrada (método main) da aplicação Java.
    public static void main(String[] args) {
        // Inicia a interface gráfica Swing de forma segura na Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> new BatalhaNaval());
    }
}
