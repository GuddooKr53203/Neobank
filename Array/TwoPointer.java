public class TwoPointer{

    public static int[] LikeSwap(int arr[]){
        int n = arr.length;
        int zeroNumber=0;
        int oneNumber=0;
        for(int i =0; i<n; i++){
            if(arr[i]==0){
                zeroNumber++;
            }
        }

       for(int i=0; i<n; i++){
        if(i<zeroNumber){
            arr[i]=0;
        }
        else{
            arr[i]=1;
        }
       }

        return arr;
    }
    public static void main(String[] args){
        int []arr = {1, 0, 0, 1, 1, 0, 1, 0, 0};

        int arr1[] = LikeSwap(arr);

        for(int i: arr1){
            System.out.print(i+" ");
        }
    }
}