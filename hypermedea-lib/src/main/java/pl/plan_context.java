package pl;

import java.util.Iterator;
import java.util.List;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.*;

/**
 * <code>pl.plan_context(Plan, Context)</code> is true if <code>Plan</code> is applicable in <code>Context</code>, defined as a logical formula.
 * If <code>Plan</code> is a variable (i.e. not ground), the action backtracks to all plans available in the agent's plan library.
 */
public class plan_context extends DefaultInternalAction {

    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        if (args.length != 2) {
            String msg = plan_context.class.getName() + " expects two arguments, " + args.length + " received";
            throw new IllegalArgumentException(msg);
        }

        if (args[0].isVar()) {
            List<Plan> plans = ts.getAg().getPL().getPlans();

            return new Iterator<Unifier>() {

                private Iterator<Plan> it = plans.iterator();

                private Unifier next;

                { find(); }

                @Override
                public boolean hasNext() {
                    return next != null;
                }

                @Override
                public Unifier next() {
                    Unifier cur = next;
                    find();
                    return cur;
                }

                private void find() {
                    while (it.hasNext()) {
                        Plan p = it.next();
                        LogicalFormula ctx = getPlanContext(p);

                        Unifier cur = un.clone();
                        
                        if (cur.unifies(args[0], p) && cur.unifies(args[1], ctx)) {
                            next = cur;
                            return;
                        }
                    }

                    next = null;
                }
                
            };
        } else {
            return un.unifies(args[1], getPlanContext((Plan) args[0]));
        }
    }

    private LogicalFormula getPlanContext(Plan p) {
        if (p.getContext() == null) return Literal.LTrue;
        else return p.getContext();
    }

}
