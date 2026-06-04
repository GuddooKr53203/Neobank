import java.util.*;
public class Target{


    static int target(int arr[], int tar){
        int ans =0;
        int n = arr.length;
        for(int i=0; i<n; i++){
            for(int j= 1+i; j<n; j++ ){
                for(int k=1+j; k<n; k++){
                    if(arr[i]+arr[j]+arr[k]== tar){
                        ans++;
                    }
                }
            }
        }

        return ans;
    }
    public static void main(String [] args){
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter size of Array");
        int n = sc.nextInt();

        int arr[] = new int[n];
        System.out.println("Enter Element");

        for(int i=0; i<n ; i++){
            arr[i] = sc.nextInt();
        }

        System.out.println("Enter Targer element");
        int target = sc.nextInt();
        System.out.println(target(arr, target));
    }
}