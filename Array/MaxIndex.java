public class MaxIndex{

    static int totalPairs(int arr[] , int value){
        int count =0;

        for(int i=0; i< arr.length-1; i++){
            for(int j=i+1; j<arr.length; j++){
                if(arr[i]+arr[j]==value){
                    count++;
                }
            }
        }

        return count;
    }
    public static void main(String[] args){
        int arr[] = {10, 21, 30, 15, 23, 27};


        int maxIndex=0;
        int maxNumber= 0;
        for(int i=0; i<arr.length; i++){

            if(arr[i]>maxNumber){
                maxNumber = arr[i];
                maxIndex =i;
            }

        }

        System.out.println(maxIndex);



        int arr1[]={4, 6, 3, 5, 8, 2, 4};
        int value =7;

        System.out.println(totalPairs(arr1, value));
    }
}