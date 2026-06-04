public class ap{
    public static void main(String[] args){
        int year = 2000;

        if(year%400 == 0 ||( year % 4==0 && year% 100!=0)){
            System.out.println("This is Leap year");
        }
        else{
            System.out.println("This is not leap year");
        }

        int ans = 12345;

        int max=Integer.MIN_VALUE;
        int min=Integer.MAX_VALUE;

        int result =0;
        while( ans> 0){

            int rev = ans%10;
            result=result*10+rev;

            max=Math.max(rev,max);
            min=Math.min(rev,min);

            ans/=10;
        }
        System.out.println(result);
        System.out.println(max);
        System.out.println(min);

        
    }
}