package pl;

import java.util.Iterator;
import java.util.List;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.*;
import jason.asSyntax.Trigger.TEOperator;
import jason.asSyntax.Trigger.TEType;

/**
 * <p>
 * Re-implementation of {@link jason.stdlib.relevant_plan}, restricted to achievement goals.
 * </p>
 * <p>
 * <code>pl.relevant_plan(Goal, Plan)</code> is true if <code>Plan</code> has triggering event <code>+!Goal</code>.
 * For example, if the agent's plan library contains a single plan, of the form <code>+!move &lt;- a .</code>, then <code>pl.relevant_plan(move, P)</code> will unify <code>P</code> with this plan. If several plans are relevant, they can all be retrieved via backtracking.
 * </p>
 */
public class relevant_plan extends DefaultInternalAction {

    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        if (args.length != 2) {
            String msg = plan_context.class.getName() + " expects two arguments, " + args.length + " received";
            throw new IllegalArgumentException(msg);
        }

        if (args[1].isVar()) {
            Literal l = (Literal) args[0];
            Trigger te = new Trigger(TEOperator.add, TEType.achieve, l);

            List<Plan> plans = ts.getAg().getPL().getCandidatePlans(te);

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

                        Unifier cur = p.isRelevant(te, un.clone());

                        if (cur != null && cur.unifiesNoUndo(args[1], p)) {
                            next = cur;
                            return;
                        }
                    }

                    next = null;
                }
                
            };
        } else {
            Trigger te = ((Plan) args[1]).getTrigger();
            return un.unifies(args[0], te.getLiteral());
        }
    }

}
