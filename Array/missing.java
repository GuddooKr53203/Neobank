import java.util.*;
public class missing{
    public static void main(String [] args){
        int arr [] = {3, 4, 6,2, 8,5,6, 7};

        int ans[] = new int[2];

        int n = arr.length;
       
        // for(int i=1; i<=n; i++){

        //     boolean status = true;
        //     int count=0;

        //     for(int j=0; j< n; j++){
        //         if(i==arr[j]){
        //             count++;
        //             status = false;
        //         }
        //     }

        //     if(status){
        //         ans[0] =i;
        //     }

        //     if(count==2){
        //         ans[1]=i;
        //     }
        // }


        // for(int i:ans){
        //     System.out.print(i+" ");
        // }

        // Arrays.sort(arr);
        // //2 3 4 5 6 6 7 8 

        // for(int i=0;i<arr.length-1;i++){

        //     //
        //     int diff=arr[i+1]-arr[i];
        //     if(arr[0] != 1){
        //         ans[0] =arr[i];
        //     }
        //     else{
        //         if(diff >1 ){
        //             ans[0]=arr[i]+1;
        //         }
        //         if(diff == 0){
        //             ans[1]=arr[i];
        //         }
        //     }
            
        // }
        //  System.out.print(Arrays.toString(ans));

        int[] temp = new int[n + 1];
        for(int i : arr){
          temp[i] = temp[i] + 1;
        }

        for(int i = 1; i <= n ; i++) {
            if(temp[i] == 0){
                ans[0]=i;
            }
            if(temp[i] == 2){
                ans[1] = i;
            }
        }
        System.out.println(Arrays.toString(ans));

    }
}