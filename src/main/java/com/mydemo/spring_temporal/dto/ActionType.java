package com.mydemo.spring_temporal.dto;

import com.mydemo.spring_temporal.workflow.TravelWorkflowImpl;

public enum ActionType {
    START {
        @Override
        public void apply(TravelWorkflowImpl state) {
        }
    },
    CONFIRM {
        @Override
        public void apply(TravelWorkflowImpl state) {
            state.setConfirmed(true);
        }
    },
    CANCEL {
        @Override
        public void apply(TravelWorkflowImpl state) {
            state.setCancelled(true);
        }
    },
    RESUME {
        @Override
        public void apply(TravelWorkflowImpl state) {
            state.setResumeSignal(true);
        }
    },
    SIGNUP {
        @Override
        public void apply(TravelWorkflowImpl state) {
        }
    },
    LOGIN {
        @Override
        public void apply(TravelWorkflowImpl state) {
        }
    },
    LOGOUT {
        @Override
        public void apply(TravelWorkflowImpl state) {
        }
    };

    public abstract void apply(TravelWorkflowImpl state);
}