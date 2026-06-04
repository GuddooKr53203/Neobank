public class num{
    public static void main(String[] args){
        int n=1234;
        int r =2;

        int result=0;

        if(r==0){
            System.out.println("0");
        }
        else{
            while(n>0){

            int rem = n%10;

            result+=rem;

            n/=10;
        }

        int repeat = result*r;
        int ans=0;

        while(repeat>0){
            int rem= repeat%10;
            ans+=rem;
            repeat/=10;

        }

        System.out.println(ans);
        }

        
    }
}