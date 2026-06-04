public class alternative{
    public static void main(String[] args){


        int []arr={2, 1, 0, 5, -4, 10, 0};
        int k =2;

        int n=arr.length;
        int count=0;
        int index =0;

        int temp[] = new int[n];

        for(int i=0; i<n; i++){
            if(arr[i]!=0){
                temp[index++]=arr[i];
                count++;

                if(count==k){
                    temp[index++]=0;
                    count=0;
                }
            }
        }

        for(int i=0; i<n; i++){
            System.out.print(temp[i]+" ");
        }
    }
}