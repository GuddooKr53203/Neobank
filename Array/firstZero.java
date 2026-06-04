public class firstZero{
    public static void main(String[] args){
        int arr[] = {1,0,2,0,1,0,2};
        
        int n = arr.length;

        int zeroCount=0;
        int oneCount =0;
        int twoCount =0;

        for(int i=0; i<n; i++){
            if(arr[i]==0){
                zeroCount++;
            }
            else if(arr[i]==1){
                oneCount++;
            }
            else{
                twoCount++;
            }
        }

        int index=0;

        int temp[] = new int[n];
        
        for(int i=0; i<zeroCount; i++){
            temp[index++]=0;
        }
        for(int i=oneCount; i>0; i--){
            temp[index++]=1;
        }
        for(int i=twoCount; i>0; i--){
            temp[index++]=2;
        }


        for(int i:temp){
            System.out.print(i+" ");
        }
    }
}