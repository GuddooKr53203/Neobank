class  Rotate_Array{

    public static int [] rotate(int[] arr, int k){
        int n = arr.length;

        k= k%n;

        int [] ans = new int [n];
        int j=0;

        for(int i=n-k; i<n; i++ ){
            ans[j++] = arr[i];
        }

        for(int i=0; i<n-k; i++){
            ans[j++] = arr[i];
        }


        return ans;
    }


    public void reverse(int [] arr , int i, int j){
        while(i<j){
            swap(arr, i, j);
            i++;
            j--;
        }
    }

    public void swap(int arr[], int i, int j){
        
    }
    public static void main(String [] args){

        int [] arr={1,2,3,4,5};
        int k=2;
        int n = arr.length;

        int []result= rotate(arr, k);

        for(int i:result){
            System.out.print(i +" ");
        } 

    }
}