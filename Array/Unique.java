import java.util.Scanner;
public class Unique{

    public static int Uni(int arr[]){
        int n = arr.length;
        int ans =0;
        for(int i=0; i<n; i++){
            for(int j=1+i; j<n; j++){
                if(arr[i]==arr[j]){
                    arr[j]=0;
                }
                else if(arr[i]>0){
                    ans =arr[i];
                }
            }
        }
        return ans;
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
        System.out.println("Output: "+Uni(arr));

    }
}