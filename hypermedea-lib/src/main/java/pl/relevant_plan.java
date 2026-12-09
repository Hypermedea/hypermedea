package pl;

import java.util.Iterator;
import java.util.List;
import java.util.logging.Logger;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.*;
import jason.asSyntax.Trigger.TEOperator;
import jason.asSyntax.Trigger.TEType;

/**
 * Re-implementation of {@link jason.stdlib.relevant_plan},
 * restricted to achievement goals.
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
