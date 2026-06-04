import java.util.Scanner;
public class largest{

    public static int SecondLargest(int arr[]){
        int max = Integer.MIN_VALUE;
        
        int second = Integer.MIN_VALUE;

        for(int i=0; i<arr.length; i++){
            if(arr[i]>=max){
                second = max;
                max =arr[i];
            }
            else if(arr[i]> second && arr[i] !=max){
                second = arr[i];
            }
        }
        return second;
    }
    public static void main(String [] sargs){
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter size of Array");
        int n = sc.nextInt();

        int arr[] = new int[n];
        System.out.println("Enter Element");

        for(int i=0; i<n ; i++){
            arr[i] = sc.nextInt();
        }
        System.out.println("Output"+SecondLargest(arr));

    }
}