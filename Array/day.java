public class day{
    public static void main (String[] args){
        String str ="sun";

        String arr[]={"mon","tue,","wed","thu","fri","sat","sun"};
        int i=0;
        int n=13;

        for(i=0; i<arr.length; i++){
            if(arr[i].equals(str)){
                break;
            }
        }

        int res =1;
        int rem =6-i;
        n=n-rem;

        if(n>0){
            res+=n/7;
        }
        System.out.println(res);


    }
}