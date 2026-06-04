public class fibonacii{
    public static void main(String[] args){
        int n =5;
        int first =0;
        int second =1;

        System.out.print(first+" ");
        System.out.print(second+" ");

        if(n==1){
            System.out.println(first);
            return;
        }
        for(int i =3; i<=n; i++){
             int temp = first+second;

             first= second;
             second =temp;

             System.out.print(second+" ");

        }

        int result =1;

        while(n>0){
            result*=n;
            n--;
        }
        System.out.println(result);


       
int num = 60;


for (int i = 2; i <= num; i++) {
    if (num % i == 0) {
        int temp = num / i;
        int count =0
        for(int j=1; j<temp; j++){
            if(temp%j==0){
                count++;
            }
        }

        if(count==2){
            System.out.println(temp);
        }

        
    }
}


    }
}