//Classe do Pet
import java.io.Serializable; //Permite converter objetos em bytes para gravá-los em arquivo
import java.time.LocalDate; //Import para poder pegar a data local
import java.time.Period; //Import para fazer comparação de período
import java.time.format.DateTimeFormatter; //Import para formatar a data

public class Pet implements Serializable { //Classe Pet implementa Serializable para que seus objetos possam ser gravados em arquivo
   private String nomePet; //Atributo de nome do pet
   private String tipoPet; //Atributo de tipo do pet
   private LocalDate dataNasc; //Atributo da data de nascimento do pet
   
   public Pet(String nomePet, String tipoPet, LocalDate dataNasc){ //Construtor: recebe os dados e guarda nos atributos
      this.nomePet = nomePet; //Guarda o nome recebido no atributo nomePet (this indica o atributo do objeto)
      this.tipoPet = tipoPet; //Guarda o tipo recebido no atributo tipoPet
      this.dataNasc = dataNasc; //Guarda a data de nascimento recebida no atributo dataNasc
   }
  
   public String getNomePet(){ //Getter do nome
      return nomePet;
   }
   
   public String getTipoPet(){ //Getter do tipo
      return tipoPet;
   }
   public LocalDate getDataNasc(){ //Getter da data
      return dataNasc;
   }
   public int getIdade(){ //Getter da idade
      Period periodo = Period.between(dataNasc, LocalDate.now()); //Compara o período da data de nascimento com a data local
      return periodo.getYears(); //Retorna o perído em anos
   }
   public String getDataNascFormatada(){ //Método para formatar a data
      DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu"); //Formato da data
      return dataNasc.format(formato); //Retorna a data no format
   }
   @Override //Sobrescreve uma função do java do para passar para a string, invés de vier em código depois ela vem texto(String)
   public String toString(){
      return String.format("%s %s %s %5d", nomePet, tipoPet, getDataNascFormatada(), getIdade()); //String já vem formatada
   }
}
