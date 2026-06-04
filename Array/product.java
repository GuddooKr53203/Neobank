class product{
    public static void main(String[] args){
        int arr[] ={3, -2, -8,4, 1,18};

        int n=arr.length;

        
        int max = Integer.MIN_VALUE;
        int result =1;

        for(int i =0; i<n-2; i++){ 
            
                result = arr[i]*arr[i+1]*arr[i+2];
                if(result>max){
                    max= result;
                }
        }
        System.out.println(max);
    }
}