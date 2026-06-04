public class Swap{

    static int[] ArraySwap(int arr[], int i, int j){
       
        while(i<j){
            arr[i] = arr[i]+arr[j];
            arr[j]= arr[i]-arr[j];
            arr[i]= arr[i]-arr[j];
            i++;
            j--;
        } 

        return arr;

    }
    public static void main(String[] args){
        int arr[] = {1, 2, 3, 4, 5,  6};

        int n = arr.length;
        
        int arr1[]= ArraySwap(arr, 0, n-1);

        for(int i: arr1){
            System.out.print(i+" ");
        }
    
    }
}