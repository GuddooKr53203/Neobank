import java.util.*;
public class Infosys{

    public static int Max(int arr[]){
        int sum =0;
        int element =0;
        int p=0;
        int fact =1;
        for(int i=0; i<arr.length; i++){
            element=arr[i];

            fact = fact*element;
        
            for(int j=2; j<=element; j++){
                if(element % j ==0 ){
                    sum= sum+j;
                    break;
                }
            }

        }

        for(int i=2; i<fact/2; i++){
            if(fact % i ==0 ){
                    sum= sum+i;
                    break;
                }
            
        }

       if(arr.length>2){
         for(int k=0; k<arr.length-1; k++){
                for(int q=k+1; q<arr.length; q++){
                    int ans =arr[k]*arr[q];

                    for(int i=2; i<=ans/2; i++){
                        if(ans% i ==0 ){
                        sum= sum+i;
                    
                    break;
                }
                }
            
            }
        }

       }

        
        return sum;

    }
    public static void main(String [] args){
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter Array Length");
        int n = sc.nextInt();

        
        int arr[] = new int [n];

        System.out.println("Enter Number Of Element");
        for(int i=0; i<n; i++){
            arr[i]= sc.nextInt();
        }

        System.out.println(Max(arr));
    }
}