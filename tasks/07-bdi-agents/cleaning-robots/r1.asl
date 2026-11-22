// mars robot 1

/* Initial beliefs */

incinerator(r2).
incinerator(r3).

// .my_name(Me) = Jason's built-in internal action that binds Me to the current agent's name

at(P) :- pos(P,X,Y) & .my_name(Me) & pos(Me,X,Y).

dist(R, D) :- 
   .my_name(Me) & pos(Me, X1, Y1) & pos(R, X2, Y2) &
   D = (X1 - X2)*(X1 - X2) + (Y1 - Y2)*(Y1 - Y2).

nearest_incinerator(R) :-
   incinerator(R) & dist(R, D) &
   not (incinerator(R2) & dist(R2, D2) & D2 < D).

/* Initial goal */

!check(slots).

/* Plans */

+!check(slots) : .my_name(Me) & not garbage(Me)
   <- next(slot);
      !check(slots).


+garbage(Me) : .my_name(Me) & not .desire(carry_to(_)) & nearest_incinerator(R)
   <- !carry_to(R).

+!carry_to(R)
   <- .drop_desire(check(slots)); // stop checking
      
      // remember where to go back
      .my_name(Me);
      ?pos(Me,X,Y);
      -+pos(last,X,Y);

      // carry garbage to r2
      !take(garb,R);

      // goes back and continue to check
      !at(last);
      !!check(slots).


+!take(S,L)
   <- !ensure_pick(S);
      !at(L);
      drop(S).

+!ensure_pick(S) : .my_name(Me) & garbage(Me)
   <- pick(garb);
      !ensure_pick(S).
+!ensure_pick(_).

+!at(L) : at(L).
+!at(L) <- ?pos(L,X,Y);
           move_towards(X,Y);
           !at(L).
