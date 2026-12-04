//Classe PetShop (MAIN)
import javax.swing.JFrame; //Import da janela (JFrame), usado no EXIT_ON_CLOSE

public class PetShop {
   public static void main(String[] args) {
      PetInterface pi = new PetInterface(700, 600); //Cria a interface em 700 x 600 pixels
      pi.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //Encerra a apliacação quando a janela é fechada pela pessoa
      pi.setLocationRelativeTo(null); //Centraliza a janela na tela porque a referência recebida é null
      pi.setVisible(true); //mostra a janela depois de criar e arrumar os componentes
   }
}
