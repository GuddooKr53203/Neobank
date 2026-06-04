public class fraction{

    public static int cgd(int n1, int n2){
        if(n2==0){
            return n1;
        }
        return cgd(n2, n2%n1);
    }
    public static void main(String[] args){

        int n1=3;
        int d1= 4;

        int n2 = 1;
        int d2 =7;
        int ans =cgd(d1, d2);
        
        System.out.println(ans);
        int first = (ans/d2)*n1;
        int second = (ans/d1)*n2;

        int result =first+second;

        System.out.println(result+"/"+ans);

    }
} 