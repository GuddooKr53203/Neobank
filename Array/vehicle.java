public class vehicle{
    public static void main(String[] args){
        int arr[] ={2,5,1,6,8};

        int date=3;
        int fine =300;

        int count=0;
        if(date%2==0){
            for(int i=0; i<arr.length; i++){
                if(arr[i]%2!=0){
                    count++;
                }
            }
        }
        else{
            for(int i=0; i<arr.length; i++){
                if(arr[i]%2==0){
                    count++;
                }
            }
        }

        int totalFine= count*fine;

        System.out.println(totalFine);
    }
}