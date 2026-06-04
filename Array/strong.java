public class strong{
    public static void main(String[] args){

        int num = 26;
        int sum =0;
        int n=num;
        
        while(n>0){

            int rem = n%10;

            int fact =1;

            while(rem>0){

                fact = fact*rem;
                rem--;
            }
            sum+=fact;

            n/=10;
        }

        if(num==sum){
            System.out.println("It is strong number");
        }else{
            System.out.println("It is not strong number");
        }
    }
}