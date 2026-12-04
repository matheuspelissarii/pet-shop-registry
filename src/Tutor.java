//Classe do Tutor
import java.util.ArrayList; //Import para o vetor dinâmico
import java.time.LocalDate; //Import para poder pegar a data local
import java.time.format.DateTimeFormatter; //Import do formatador de data
import java.time.Period; //Import para comparação de períodos
import java.io.Serializable; //Permite converter objetos em bytes para gravá-los em arquivo

public class Tutor implements Serializable{ //Classe Tutor implementa Serializable para que seus objetos possam ser gravados em arquivo
   private int cod;
   private String nomeTutor;
   private String endereco;
   private LocalDate dataNasc;
   private ArrayList<Pet> pets = new ArrayList<Pet>();
   
   public Tutor(int cod, String nt, String ende, LocalDate dtn){ //Construtor do Tutor
   this.cod = cod;
   nomeTutor = nt;
   endereco = ende;
   dataNasc = dtn;
   }
   
   public boolean incluiPet(String nomePet, String tipoPet, LocalDate dataNasc){ //Método que inclui o pet na lista do tutor
      for(Pet t: pets){ //Para cada pet t em pets
         if(t.getNomePet().equalsIgnoreCase(nomePet)){ //Verifica se já existe este pet
            return false;}
         }  
       pets.add(new Pet(nomePet, tipoPet, dataNasc)); //adiciona o pet no vetor dinâmico
       return true;
   }
   
   public boolean excluiPet(String nomePet){ //Método para tirar pet da lista
      for(Pet t: pets){ //Para cada pet t em pets
         if(t.getNomePet().equalsIgnoreCase(nomePet)){ //Verifica se o nome é igual ao digitado para tirar o pet
            pets.remove(t); //Tira o pet do vetor dinâmico
            return true;
            }
         }  
       return false; 
   }
   
   
   public int numPets(){ //Método para ver quantos pets tem no vetor dinâmico de pets
      return pets.size(); //Usa o .size para ver quantos tem no vetor
   }
   
   public int getCod(){ //Getter para pegar o código
      return cod;
   }
   
   public String getNomeTutor(){ //Getter para pegar o nome do tutor
      return nomeTutor;
   }
   
   public int getIdade(){ //Método para pegar a idade do tutor
      Period periodo = Period.between(dataNasc, LocalDate.now()); //Compara o período da data de nascimento do tutor com a data local
      return periodo.getYears(); //Retorna a idade do tutor em anos
   }
   
   public String getDataNascFormatada(){ //Método para formatar a data de nascimento no padrão
      DateTimeFormatter formatada = DateTimeFormatter.ofPattern("dd/MM/yyyy"); //Formato para a data
      return dataNasc.format(formatada); //Retorna a data formatada no formato
   }
    
   @Override //Sobrescreve uma função do java do para passar para a string, invés de vier em código depois ela vem texto(String)
   public String toString(){
      String texto = "Cod. do tutor: " + cod + "\n"; //Formato que o texto vai sair
      texto += "Nome...........: " + getNomeTutor() + "\n"; //Formato que o texto vai sair
      texto += "Data nascimento: " + getDataNascFormatada() + " (" + getIdade() + " anos)\n"; //Formato que o texto vai sair
      texto += "Endereço.......: " + endereco + "\n"; //Formato que o texto vai sair
      texto += "- Relação de Pets:"; //Formato que o texto vai sair
      for(Pet p:pets){ //Para todo pet p em pets
         texto += "\n" + p.toString(); //Formato que o texto vai sair
      }
    return texto;
    }
      public Pet getPet(String nomePet){ //Método para procurar o pet pelo nome e devolve ele
      for(Pet p: pets){ //Para cada pet p em pets
         if(p.getNomePet().equalsIgnoreCase(nomePet)){ //Se o nome for igual ele retorna o pet
            return p;
         }
      }
      return null;
   }
}
