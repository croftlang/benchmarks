/* The Computer Language Benchmarks Game
 * https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
 *
 * Contributed by Sebastien Loisel
 *
 * croftlang/benchmarks: each sum of a row is kept in a local variable and
 * stored once, and each term divides by A's denominator, as the Go #1
 * program (contributed by chaishushan) does. The original multiplied by
 * 1.0 / denominator and added to Au[i] in place.
 */

#include <stdio.h> 
#include <stdlib.h>
#include <math.h>

double eval_A(int i, int j) { return (i+j)*(i+j+1)/2+i+1; }

void eval_A_times_u(int N, const double u[], double Au[])
{
  int i,j;
  for(i=0;i<N;i++)
    {
      double sum=0;
      for(j=0;j<N;j++) sum+=u[j]/eval_A(i,j);
      Au[i]=sum;
    }
}

void eval_At_times_u(int N, const double u[], double Au[])
{
  int i,j;
  for(i=0;i<N;i++)
    {
      double sum=0;
      for(j=0;j<N;j++) sum+=u[j]/eval_A(j,i);
      Au[i]=sum;
    }
}

void eval_AtA_times_u(int N, const double u[], double AtAu[])
{ double v[N]; eval_A_times_u(N,u,v); eval_At_times_u(N,v,AtAu); }

int main(int argc, char *argv[])
{
  int i;
  const int N = ((argc == 2) ? atoi(argv[1]) : 100);
  double u[N],v[N],vBv,vv;
  for(i=0;i<N;i++) u[i]=1;
  for(i=0;i<10;i++)
    {
      eval_AtA_times_u(N,u,v);
      eval_AtA_times_u(N,v,u);
    }
  vBv=vv=0;
  for(i=0;i<N;i++) { vBv+=u[i]*v[i]; vv+=v[i]*v[i]; }
  printf("%0.9f\n",sqrt(vBv/vv));
  return 0;
}

