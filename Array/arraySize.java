public class arraySize{
    public static void main(String[] args){
        int arr[]={3,4,5,8,9};

        int count =1;
        for(int i=1; i<arr.length; i++){
            if(arr[0]<arr[i]){
                count++;
            }
        }
        System.out.println(count);
    }
}