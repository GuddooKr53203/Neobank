class endzero{
    public static void main(String args[]){
        int arr[]= {2,5,0,8,0,8,3,9,0};

        int count=0;
        int index=0;

        int tempo[]= new int [arr.length];
        for(int i=0; i<arr.length; i++){
            if(arr[i]!= 0){
                tempo[index++]= arr[i];
                count++;
            }
        }


        for(int i =count; i<arr.length; i++ ){
            tempo[count++]=0;
        }


        for(int i=0; i< arr.length; i++){
             System.out.print( tempo[i]+ " ");
        }
    }
}