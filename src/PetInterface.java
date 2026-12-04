// ***** Classe PetInterface ***********************************************
// Janela principal do Cadastro de Pets(JFrame). Define todas as telas e
// executa as operações do cadastro: cadastrar tutor + pets, imprimir, buscar,
// excluir tutor, excluir pet e encerrar. Também concentra a persistência:
// recuperaDados() lê o arquivo Pets.dat no início da sessão e gravaDados()
// salva o cadastro completo após cada operação que altera os dados.
// Baseada no Exemplo Orientador (PessoaInterface).

//Imports da interface gráfica (janelas, botões, campos, imagem)
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.image.BufferedImage;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.imageio.ImageIO;

//Imports para algumas lógicas
import java.util.ArrayList; //Vetor dinâmico
import java.time.LocalDate; //Data local

//Imports para a gravação e recuperação do arquivo
import java.io.File; //Ver se o arquivo existe
import java.io.FileInputStream; //Lê os bytes do arquivo
import java.io.FileOutputStream; //Escreve os bytes no arquivo
import java.io.ObjectInputStream; //Lê os bytes e reconstrói os objetos
import java.io.ObjectOutputStream; //Converte os objetos em bytes e grava
import java.io.IOException; //Exceção de entrada/saída (erro ao ler ou gravar)
import java.io.EOFException; //Exceção de fim de arquivo antes do esperado

public class PetInterface extends JFrame{
   private static ArrayList<Tutor> tutores = new ArrayList<Tutor>(); //Vetor dinâmico dos tutores 
   private static String arqDados = "Pets.dat"; //Para salvar o arquivo
   private static boolean leituraValida = false; //Verificar se a leitura foi válida
   private static JTextArea logArea = new JTextArea("", 10, 66); //Área de log: 10 linhas, 66 colunas
   private static int sizeLog = 0; //Contador de mensagens do log
   private static Font f = new Font("Monospaced", Font.PLAIN, 13); //Fonte de largura fixa (alinha as colunas)
   private static final String[] option = {"Cadastrar", "Imprimir cadastro",
      "Buscar por codigo", "Excluir tutor", "Excluir pet", "Encerrar"}; //Textos dos botões
   private int largura, altura;   
   
   //Interface
   public PetInterface(int largura, int altura){ //Construtor da janela principal
      super("CADASTRO DE PETS"); //Título da janela
      this.largura = largura;
      this.altura = altura;
      setLayout(new FlowLayout()); //Organiza os componentes automaticamente

      JPanel painel = new JPanel(); //Painel que contém todos os elementos da tela
      painel.setPreferredSize(new Dimension(largura, altura)); //Tamanho do painel
      add(painel); //Coloca o painel na janela

      ButtonHandler handler = new ButtonHandler(); //Objeto que trata os cliques dos botões
      for (int k = 0; k < option.length; k++){ //Cria um botão para cada opção
         JButton botao = new JButton(option[k]);
         botao.addActionListener(handler); //Liga o botão ao tratador de cliques
         painel.add(botao);
      }

      painel.add(new JLabel("Log de ações realizadas na sessão.")); //Título da área de log
      Box box = Box.createHorizontalBox(); //Caixa para a área de log
      logArea.setFont(f); //Fonte da área de log
      logArea.setEditable(false); //Usuário não pode escrever no log
      box.add(new JScrollPane(logArea)); //Área de log com barra de rolagem
      painel.add(box);

      BufferedImage imgDecor = null; //Imagem da faixa decorativa
      try{
         imgDecor = ImageIO.read(new File("pets.jpg")); //Lê a imagem da pasta do programa
      }
      catch(IOException e){ //Se não achar ou não conseguir ler a imagem
         imgDecor = null;
      }
      JPanel decor = new JPanel(); //Painel da faixa decorativa
      if (imgDecor != null)
         decor.add(new JLabel(new ImageIcon(imgDecor))); //Coloca a imagem no painel
      else
         writeLog("Não foi possível carregar pets.jpg.");
      painel.add(decor);

      int n = recuperaDados(); //Recupera os dados do arquivo 
      if (n == -1){
         popularCadastro();
         if (gravaDados())
            writeLog("Cadastro inicial criado e gravado em " + arqDados);
      }
      else if (n == -2){
         writeLog("ATENCAO: alteracoes nao serao gravadas nesta sessao");
      }
      else {
         writeLog(n + " tutor(es) recuperado(s) de " + arqDados);
      }

      pack(); //Ajusta o tamanho da janela aos componentes
   }

   private class ButtonHandler implements ActionListener{ //Classe interna que trata os cliques dos botões
      @Override
      public void actionPerformed(ActionEvent event){ //Executado a cada clique em um botão
         String cmd = event.getActionCommand(); //Texto do botão clicado
         if (cmd.equals(option[0]))
            cadastrarTutorPets();
         else if (cmd.equals(option[1]))
            imprimirCadastro();
         else if (cmd.equals(option[2]))
            buscarTutor();
         else if (cmd.equals(option[3]))
            excluirTutor();
         else if (cmd.equals(option[4]))
            excluirPet();
         else if (cmd.equals(option[5]))
            encerrar();
      }
   }

   private void encerrar(){ //Método para encerrar o programa
      dispose(); //Fecha a janela principal
      System.exit(0); //Encerra o programa
   }

   // ===== Métodos auxiliares das telas =====

   private static JTextArea criaArea(int linhas, int colunas){ //Cria uma área de texto só para leitura com a fonte padrão
      JTextArea area = new JTextArea("", linhas, colunas);
      area.setFont(f);
      area.setEditable(false);
      return area;
   }

   private JFrame criaJanela(String titulo, int alt){ //Cria uma janela auxiliar (o X fecha só ela)
      JFrame jf = new JFrame(titulo);
      jf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
      jf.setSize(largura, alt);
      jf.setLayout(new FlowLayout(FlowLayout.LEADING));
      jf.setLocationRelativeTo(null);
      return jf;
   }

   private static Tutor localizaTutor(int cod){ //Procura o tutor pelo código (null se não existir)
      for (Tutor t : tutores)
         if (t.getCod() == cod)
            return t;
      return null;
   }

   private static int leCodigo(JFrame janela, JTextField campo){ //Converte o código digitado; devolve -1 se for inválido
      try{
         int c = Integer.parseInt(campo.getText().trim()); //Texto -> número
         if (c <= 0){
            JOptionPane.showMessageDialog(janela, "O código deve ser um inteiro positivo.");
            return -1;
         }
         return c;
      }
      catch(NumberFormatException e){ //Não é número inteiro (ou está vazio)
         JOptionPane.showMessageDialog(janela, "Digite um código inteiro.");
         return -1;
      }
   }

   private static LocalDate leData(JFrame janela, JTextField dia, JTextField mes, JTextField ano, String quem){ //Lê e valida a data dos 3 campos; devolve null se for inválida
      int d, m, a;
      try{
         d = Integer.parseInt(dia.getText().trim());
         m = Integer.parseInt(mes.getText().trim());
         a = Integer.parseInt(ano.getText().trim());
      }
      catch(NumberFormatException e){ //Algum campo vazio ou com letra
         JOptionPane.showMessageDialog(janela, "Dia, mês e ano de nascimento do " + quem + " devem ser números inteiros.");
         return null;
      }
      if (!validaData(d, m, a)){ //Mesma validação da versão texto (existe, ano positivo, não futura)
         JOptionPane.showMessageDialog(janela, "Data de nascimento do " + quem + " inválida (inexistente ou no futuro).");
         return null;
      }
      return LocalDate.of(a, m, d);
   }

   // ===== Cadastrar tutor + pets =====

   private void cadastrarTutorPets(){ //Abre o formulário de cadastro
      CadastroFrame cf = new CadastroFrame();
      cf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //Fechar no X descarta o formulário sem gravar
      cf.pack();
      cf.setLocationRelativeTo(null);
      cf.setVisible(true);
   }

   private class CadastroFrame extends JFrame{ //Janela do formulário de cadastro
      private JTextField nomeTutor = new JTextField(30), endereco = new JTextField(30);
      private JTextField diaT = new JTextField(2), mesT = new JTextField(2), anoT = new JTextField(4);
      private JTextField nomePet = new JTextField(12), tipoPet = new JTextField(10);
      private JTextField diaP = new JTextField(2), mesP = new JTextField(2), anoP = new JTextField(4);
      private JTextArea listaPets = criaArea(5, 45); //Mostra os pets já incluídos no formulário
      private ArrayList<Pet> petsNovos = new ArrayList<Pet>(); //Pets provisórios: só entram no cadastro ao confirmar
      private JButton incluir = new JButton("Incluir pet");
      private JButton confirmar = new JButton("Confirmar cadastro");
      private JButton cancelar = new JButton("Cancelar");

      public CadastroFrame(){
         super("CADASTRAR TUTOR + PETS");
         Box tela = Box.createVerticalBox(); //Empilha as linhas do formulário uma embaixo da outra
         JPanel l;

         l = new JPanel(new FlowLayout(FlowLayout.LEADING)); //Linha: nome do tutor
         l.add(new JLabel("Nome do tutor")); l.add(nomeTutor);
         tela.add(l);
         l = new JPanel(new FlowLayout(FlowLayout.LEADING)); //Linha: endereço
         l.add(new JLabel("Endereço")); l.add(endereco);
         tela.add(l);
         l = new JPanel(new FlowLayout(FlowLayout.LEADING)); //Linha: data do tutor
         l.add(new JLabel("Nascimento (dd/mm/aaaa)"));
         l.add(diaT); l.add(new JLabel("/")); l.add(mesT); l.add(new JLabel("/")); l.add(anoT);
         tela.add(l);

         l = new JPanel(new FlowLayout(FlowLayout.LEADING)); //Linha: nome e tipo do pet
         l.add(new JLabel("Nome do pet")); l.add(nomePet);
         l.add(new JLabel("Tipo")); l.add(tipoPet);
         tela.add(l);
         l = new JPanel(new FlowLayout(FlowLayout.LEADING)); //Linha: data do pet + botão incluir
         l.add(new JLabel("Nascimento do pet"));
         l.add(diaP); l.add(new JLabel("/")); l.add(mesP); l.add(new JLabel("/")); l.add(anoP);
         l.add(incluir);
         tela.add(l);
         l = new JPanel(new FlowLayout(FlowLayout.LEADING)); //Linha: lista dos pets incluídos
         l.add(new JScrollPane(listaPets));
         tela.add(l);
         l = new JPanel(new FlowLayout(FlowLayout.LEADING)); //Linha: confirmar e cancelar
         l.add(confirmar); l.add(cancelar);
         tela.add(l);
         add(tela);

         listaPets.setText("<nenhum pet incluído>");
         FormHandler fh = new FormHandler(); //Um ouvinte para os 3 botões do formulário
         incluir.addActionListener(fh);
         confirmar.addActionListener(fh);
         cancelar.addActionListener(fh);
      }

      private void incluirPet(){ //Valida o pet e coloca na lista provisória
         String n = nomePet.getText().trim();
         String t = tipoPet.getText().trim();
         if (n.equals("") || t.equals("")){
            JOptionPane.showMessageDialog(this, "Informe nome e tipo do pet.");
            return;
         }
         for (Pet p : petsNovos) //Não deixa repetir o nome do pet para o mesmo tutor
            if (p.getNomePet().equalsIgnoreCase(n)){
               JOptionPane.showMessageDialog(this, "Pet " + n + " já incluído para este tutor.");
               return;
            }
         LocalDate data = leData(this, diaP, mesP, anoP, "pet");
         if (data == null)
            return; //Data inválida: mantém os campos para corrigir
         petsNovos.add(new Pet(n, t, data));
         listaPets.setText(""); //Reescreve a lista com todos os pets incluídos
         for (Pet p : petsNovos)
            listaPets.append(p.toString() + "\n");
         nomePet.setText(""); tipoPet.setText(""); //Limpa os campos do pet para o próximo
         diaP.setText(""); mesP.setText(""); anoP.setText("");
      }

      private void confirmarCadastro(){ //Valida o tutor, inclui no cadastro e grava
         String n = nomeTutor.getText().trim();
         String e = endereco.getText().trim();
         if (n.equals("") || e.equals("")){
            JOptionPane.showMessageDialog(this, "Informe nome e endereço do tutor.");
            return;
         }
         LocalDate dataT = leData(this, diaT, mesT, anoT, "tutor");
         if (dataT == null)
            return;
         if (petsNovos.size() == 0){ //Todo tutor deve ter ao menos um pet
            JOptionPane.showMessageDialog(this, "Inclua ao menos um pet antes de confirmar.");
            return;
         }
         Tutor t = new Tutor(geraCodTutor(), n, e, dataT);
         for (Pet p : petsNovos)
            t.incluiPet(p.getNomePet(), p.getTipoPet(), p.getDataNasc());
         tutores.add(t);
         if (!gravaDados()){ //Gravação falhou: desfaz
            tutores.remove(t);
            JOptionPane.showMessageDialog(this, "Tutor não cadastrado: falha ao gravar.");
            return;
         }
         JOptionPane.showMessageDialog(this, "Tutor " + t.getCod() + " - " + n + " cadastrado.");
         writeLog("Cadastrado: tutor " + t.getCod() + " - " + n + " (" + t.numPets() + " pet(s))");
         dispose(); //Fecha o formulário
      }

      private class FormHandler implements ActionListener{ //Ouvinte dos botões do formulário
         @Override
         public void actionPerformed(ActionEvent evento){
            if (evento.getSource() == incluir) //getSource devolve o botão que foi clicado
               incluirPet();
            else if (evento.getSource() == confirmar)
               confirmarCadastro();
            else
               dispose(); //Cancelar: fecha sem gravar nada
         }
      }
   }

   // ===== Imprimir =====

   private void imprimirCadastro(){ //Abre uma janela com todos os tutores e pets
      JFrame jf = criaJanela("CADASTRO IMPRESSO", 420);
      JTextArea cadArea = criaArea(20, 70);
      jf.add(new JScrollPane(cadArea));
      if (tutores.size() == 0){ //Se não há tutores cadastrados
         cadArea.append("<Cadastro vazio>");
         writeLog("Impressão: cadastro vazio");
      }
      else {
         for (Tutor t : tutores) //Para cada tutor t em tutores
            cadArea.append(t.toString() + "\n\n"); //Escreve o tutor (com seus pets) na área
         writeLog("Cadastro impresso");
      }
      cadArea.setCaretPosition(0); //Mostra o começo da lista
      jf.setVisible(true);
   }

   // ===== Buscar =====

   private void buscarTutor(){ //Abre a janela de busca por código
      JFrame jf = criaJanela("BUSCA POR CODIGO", 300);
      JTextField codBus = new JTextField(4);
      JButton buscar = new JButton("Buscar");
      JTextArea res = criaArea(10, 70);
      buscar.addActionListener(new BuscarHandler(jf, codBus, res));
      jf.add(new JLabel("Cod. do tutor:"));
      jf.add(codBus);
      jf.add(buscar);
      jf.add(new JScrollPane(res));
      jf.setVisible(true);
   }

   private class BuscarHandler implements ActionListener{ //Ouvinte do botão Buscar
      private JFrame janela;
      private JTextField codBus;
      private JTextArea res;

      public BuscarHandler(JFrame janela, JTextField codBus, JTextArea res){ //Recebe os componentes da janela de busca
         this.janela = janela;
         this.codBus = codBus;
         this.res = res;
      }

      @Override
      public void actionPerformed(ActionEvent evento){
         int cod = leCodigo(janela, codBus);
         if (cod == -1)
            return;
         Tutor t = localizaTutor(cod);
         if (t == null){
            res.setText("Tutor com codigo " + cod + " inexistente.");
            writeLog("Busca: tutor " + cod + " inexistente");
         }
         else {
            res.setText("--- Tutor localizado ---\n" + t.toString());
            writeLog("Busca: tutor " + cod + " - " + t.getNomeTutor());
         }
      }
   }

   // ===== Excluir tutor =====

   private void excluirTutor(){ //Abre a janela de exclusão de tutor
      JFrame jf = criaJanela("EXCLUIR TUTOR (+PETS)", 160);
      JTextField codExc = new JTextField(4);
      JButton excluir = new JButton("Excluir tutor");
      JTextArea res = criaArea(2, 70);
      excluir.addActionListener(new ExcluirTutorHandler(jf, codExc, res));
      jf.add(new JLabel("Cod. do tutor:"));
      jf.add(codExc);
      jf.add(excluir);
      jf.add(new JScrollPane(res));
      jf.setVisible(true);
   }

   private class ExcluirTutorHandler implements ActionListener{ //Ouvinte do botão Excluir tutor
      private JFrame janela;
      private JTextField codExc;
      private JTextArea res;

      public ExcluirTutorHandler(JFrame janela, JTextField codExc, JTextArea res){
         this.janela = janela;
         this.codExc = codExc;
         this.res = res;
      }

      @Override
      public void actionPerformed(ActionEvent evento){
         int cod = leCodigo(janela, codExc);
         if (cod == -1)
            return;
         Tutor t = localizaTutor(cod);
         if (t == null){
            res.setText("Tutor com codigo " + cod + " inexistente.");
            writeLog("Exclusão: tutor " + cod + " inexistente");
            return;
         }
         int pos = tutores.indexOf(t); //Guarda a posição para poder desfazer
         tutores.remove(t);
         if (!gravaDados()){ //Gravação falhou: devolve o tutor na mesma posição
            tutores.add(pos, t);
            res.setText("Exclusão não realizada: falha ao gravar.");
            return;
         }
         res.setText("Tutor (+pets) com codigo " + cod + " excluido com sucesso!");
         writeLog("Excluído: tutor " + cod + " - " + t.getNomeTutor());
         codExc.setText("");
      }
   }

   // ===== Excluir pet =====

   private void excluirPet(){ //Abre a janela de exclusão de pet
      JFrame jf = criaJanela("EXCLUIR PET", 170);
      JTextField codTut = new JTextField(4);
      JTextField nomePet = new JTextField(12);
      JButton excluir = new JButton("Excluir pet");
      JTextArea res = criaArea(2, 70);
      excluir.addActionListener(new ExcluirPetHandler(jf, codTut, nomePet, res));
      jf.add(new JLabel("Cod. do tutor:"));
      jf.add(codTut);
      jf.add(new JLabel("Nome do pet:"));
      jf.add(nomePet);
      jf.add(excluir);
      jf.add(new JScrollPane(res));
      jf.setVisible(true);
   }

   private class ExcluirPetHandler implements ActionListener{ //Ouvinte do botão Excluir pet
      private JFrame janela;
      private JTextField codTut, nomePet;
      private JTextArea res;

      public ExcluirPetHandler(JFrame janela, JTextField codTut, JTextField nomePet, JTextArea res){
         this.janela = janela;
         this.codTut = codTut;
         this.nomePet = nomePet;
         this.res = res;
      }

      @Override
      public void actionPerformed(ActionEvent evento){
         int cod = leCodigo(janela, codTut);
         if (cod == -1)
            return;
         Tutor tutor = localizaTutor(cod);
         if (tutor == null){
            res.setText("Tutor com codigo " + cod + " inexistente.");
            writeLog("Exclusão de pet: tutor " + cod + " inexistente");
            return;
         }
         String nome = nomePet.getText().trim();
         Pet removido = tutor.getPet(nome); //Guarda o pet antes de excluir
         if (removido == null){
            res.setText("Pet " + nome + " não encontrado para o tutor " + tutor.getNomeTutor() + ".");
            writeLog("Exclusão de pet: " + nome + " não encontrado");
            return;
         }
         tutor.excluiPet(nome);
         boolean tutorRemovido = false;
         if (tutor.numPets() == 0){ //Regra: tutor sem pets não permanece no cadastro
            tutores.remove(tutor);
            tutorRemovido = true;
         }
         if (!gravaDados()){ //Gravação falhou: desfaz
            tutor.incluiPet(removido.getNomePet(), removido.getTipoPet(), removido.getDataNasc());
            if (tutorRemovido)
               tutores.add(tutor);
            res.setText("Exclusão não realizada: falha ao gravar.");
            return;
         }
         String msg = "Pet " + nome + " excluido com sucesso!";
         if (tutorRemovido)
            msg += " Tutor " + tutor.getNomeTutor() + " excluido por não possuir mais pets.";
         res.setText(msg);
         writeLog(msg);
         nomePet.setText("");
      }
   }

   //Interface   
   public static boolean gravaDados(){ //Método para gravar dados em arquivo
      if(!leituraValida){  //Verifica se foi possível fazer a leitura
         writeLog("Gravacao bloqueada: o arquivo nao foi lido corretamente "); //Se não foi possível fazer ele imprime isso
         return false;
      }
      ObjectOutputStream saida = null; //Não aponta para nada
      try{ //Try ele executa, se der erro em uma parte ele vai para o catch
         saida = new ObjectOutputStream(new FileOutputStream(arqDados));  //Abre (ou cria) o arquivo para gravar objetos convertidos em bytes
         saida.writeInt(tutores.size()); //Escreve primeiro a quantidade de tutores (para a leitura saber quantos ler)
         for(Tutor t: tutores){ //Para cada tutor t em tutores
            saida.writeObject(t);  //Escreve os tutores, e seus dados e pets
         }
         return true; //Avisa que deu certo
      }
      catch(IOException e){  //Se o try dá errado ele executa o catch vendo se deu erro de Input e Output
         writeLog("Erro ao gravar " + arqDados + ": " + e.getMessage());
         return false;
      }
      finally{ //Finally sempre executa
         if (saida != null){ //Se não tinha tutores ele fecha o arquivo
            try{ //Executa o try, se der errado ele vai pro catch
               saida.close(); //Tenta fechar o arquivo
            }
            catch (IOException e){ //Se não conseguiu fechar o arquivo dá erro de Input e Output
               writeLog("Erro ao fechar " + arqDados);
            }
         }
      }
   }   

   public static void writeLog(String s){ //Método para escrever uma mensagem na área de log
      if (sizeLog == 0) //Se for a primeira mensagem
         logArea.append("LOG CRIADO..."); //Escreve o cabeçalho uma única vez
      logArea.append("\n- " + s); //Acrescenta a mensagem numa nova linha
      sizeLog++; //Conta mais uma mensagem
   }

   public static int recuperaDados(){ //Método para recuperar dados já salvos
      if (!new File(arqDados).exists()){  //Verifica se tem arquivos antigos
         leituraValida = true; //Se não tem ele vai fazer a população
         return -1;
      }
      ObjectInputStream entrada = null;  //Aponta para nada
      try{ //Try executa, se der errado vai para o catch
         entrada = new ObjectInputStream(new FileInputStream(arqDados)); //Prepara para fazer a leitura do arquivo
         int n = entrada.readInt();  
         for(int i = 0; i < n; i++){ //Vai fazer para todos os tutores
            tutores.add((Tutor) entrada.readObject()); //Para cada tutor ele vai ler o objeto
         }
         leituraValida = true;  //Se a leitura deu certo
         return n;
      }
      catch (EOFException e){ //Se deu algo errado no try ele fala se deu erro de End of File
         writeLog("Arquivo " + arqDados + " incompleto");
      }
      catch (ClassNotFoundException e){ //Se deu algo errado no try ele fala se deu erro de classe não encontrada
         writeLog("Dados do arquivo incompativeis: " + e.getMessage());
      }
      catch (IOException e){ //Se deu algo errado no try ele fala se deu erro de Input e Output
         writeLog("Erro ao ler " + arqDados + ": " + e.getMessage());
      }
      finally{ //Finally sempre executa
         if (entrada != null){ //Se a entrada é vazia ele fecha o arquivo
            try{ //Faz o try para fechar o arquivo, se dá errado ele vai pro catch
               entrada.close();
            }
            catch(IOException e){ //Catch de erro de Input e Output
               writeLog("Erro ao fechar " + arqDados);
            }
         }
      }
      tutores.clear();  
      return -2; 
   }

   public static void popularCadastro(){ //Método que usa construtores para fazer a população do programa se não tiver cadastros já feitos
      Tutor t;
      
      t = new Tutor(geraCodTutor(), "Zeca Silva", "Rua Tupi, 32", LocalDate.of(2000, 5, 11)); //Construtor de uma pessoa
      t.incluiPet("Bilu", "Gato", LocalDate.of(2019, 3, 15)); //Construtor de um pet
      t.incluiPet("Wilson", "Canário", LocalDate.of(2021, 11, 8)); //Construtor de um pet
      tutores.add(t);
      writeLog(t.getNomeTutor() + ": cadastrado.");

      t = new Tutor(geraCodTutor(), "Maria Lopes", "Av. Sergipe, 421", LocalDate.of(1988, 2, 22)); //Construtor de uma pessoa
      t.incluiPet("Loro", "Papagaio", LocalDate.of(2023, 9, 2)); //Construtor de um pet
      tutores.add(t);
      writeLog(t.getNomeTutor() + ": cadastrado.");

      t = new Tutor(geraCodTutor(), "Roberto Silva", "Rua Paraná, 80", LocalDate.of(1995, 8, 17)); //Construtor de uma pessoa
      t.incluiPet("Nina", "Cão", LocalDate.of(2010, 1, 20)); //Construtor de um pet
      tutores.add(t);
      writeLog(t.getNomeTutor() + ": cadastrado.");        
   }

   public static int geraCodTutor(){ //Método para gerar o código do tutor
      if(tutores.size() == 0){
         return 1;
      }
      else{
         return tutores.get(tutores.size() - 1).getCod() + 1; 
      }
   }

   public static boolean validaData(int dia, int mes, int ano) { //Método para validação da data
      LocalDate hoje = LocalDate.now();
      if (ano < 1 || ano > hoje.getYear())
         return false;
      if (mes < 1 || mes > 12)
         return false;

      int diasNoMes = 31;
      if (mes == 4 || mes == 6 || mes == 9 || mes == 11)
         diasNoMes = 30;
      else if (mes == 2) {
         boolean bissexto = (ano % 4 == 0 && ano % 100 != 0) || (ano % 400 == 0);
         diasNoMes = bissexto ? 29 : 28;
      }
      if (dia < 1 || dia > diasNoMes)
         return false;

      return !LocalDate.of(ano, mes, dia).isAfter(hoje);
   }
}
