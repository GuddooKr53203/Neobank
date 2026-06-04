import java.util.Scanner;
public class TCS1{
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();

        double hp =n;
        double sad = 0;

        for(int i =1; i<=2; i++){

        
        double newhp=hp*0.70;
        sad=sad+newhp;
        hp=hp-newhp;

        double newsad=sad*0.5;
        hp=hp+newsad;
        sad=sad-newsad;


        //    double new_Happy= hp*0.3 + sad*0.5;

        //      double new_Sad= hp*0.7 + sad*0.5;

        //      hp=new_Happy;
        //      sad=new_Sad;


        }

        System.out.println(Math.round(hp)+" "+Math.round(sad));


    }
}