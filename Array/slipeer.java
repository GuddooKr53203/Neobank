public class slipeer{
    public static void main(String[] args){
        String arr[] ={"7L", "7R","7L", "8L","6R", "7R","8R", "6R",};

        int n = arr.length;
        int count =0;


        for(int i=0; i<n-1; i++){
            
            String str = arr[i];
            for(int j=i+1; j<n; j++){
                String str1 = arr[j];

                if(str.charAt(1)=='L'){
                    if(str.charAt(0)==(str1.charAt(0)) && str1.charAt(1)=='R'){
                        count ++;
                        break;
                    }
                }

            }
        }



        System.out.println(count);
    }
}