/*
Input -> first line - a integer which represents the minimum charge required for a laptop to work
Second line -> a int array seperated by comma which is present charge of laptops 

we have to print total how many laptops will work

*/
import java.util.Scanner;

public class Tcs {
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);

        //System.out.println("Minimum requed charge");

        int minCharge = sc.nextInt();


        sc.nextLine();
       // System.out.println("your charge laptop");
        String str = sc.nextLine();


        int count =0;

        String arr[]= str.split(",");
        for(int i=0; i< arr.length; i++){
            String ch = arr[i];
            int ab =Integer.parseInt(ch);
            
            if(minCharge<ab){
                count++;
            }
        }

        System.out.println(count);    

    }
}