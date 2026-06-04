import java.util.*;
public class automorphic{
    public static void main(String[] args){

        int num =125;
        int n=num;
        int count=0;
        
        while(n>0){
            count++;
            n/=10;
        }

        int square = num*num;

        int divisor = (int) Math.pow(10, count);

        int temp = square%divisor;


        if(num == temp ){
            System.out.println("Yes Automorphic");
        }
        else{
             System.out.println("No Automorphic");
        }



        
    }
}