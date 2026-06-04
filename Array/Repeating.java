import java.util.*;
public class Repeating{

    public static int repeating(int arr[]){
        int count =0;

        for(int i=0; i<arr.length; i++){
            for(int j=i+1; j<arr.length; j++){
                if(arr[i] == arr[j]){
                    return arr[i];
                }
            }
        }

        return -1;
    }
    public static void main(String[] args){
        //int arr [] ={1, 5, 3, 4, 6, 5, 3, 4};

        Scanner sc = new Scanner(System.in); 

        System.out.println("Enter number of element");
        int n = sc.nextInt();

        int arr[] = new int [n];
        for(int i=0; i<n; i++){
            arr[i]= sc.nextInt();
        }

        System.out.println(repeating(arr));
    }
}